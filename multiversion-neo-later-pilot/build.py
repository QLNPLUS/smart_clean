"""Build a SmartClean NeoForge 1.0.12-only branch migration experiment from pinned Git commits."""
import argparse
from pathlib import Path
import re, subprocess, os, hashlib, json, zipfile, struct

PILOT = Path(__file__).resolve().parent
REPO = PILOT.parent
JAVA = Path('src/main/java')
TARGETS = ('26.2-neoforge', '26.3-neoforge', '26.4-neoforge')


def sha(data): return hashlib.sha256(data).hexdigest()


def git(*args):
    return subprocess.check_output(['git','-C',str(REPO),*args])


def matrix():
    return json.loads((PILOT/'targets.json').read_text('utf8'))


def gradle(path, java, tasks, offline):
    if not java or not (Path(java)/'bin'/('java.exe' if os.name=='nt' else 'java')).is_file():
        raise ValueError('Set JAVA17_HOME, JAVA21_HOME and JAVA25_HOME')
    wrapper = path / ('gradlew.bat' if os.name=='nt' else 'gradlew')
    cmd = [*([] if os.name=='nt' else ['sh']),str(wrapper),*tasks,'--console=plain','--max-workers=2','--no-daemon',
           *(['--offline'] if offline else [])]
    env={**os.environ, 'JAVA_HOME':str(java),'PATH':str(Path(java)/'bin')+os.pathsep+os.environ.get('PATH','')}
    print('>', *cmd, flush=True);subprocess.run(cmd,cwd=path,env=env,check=True)


def pins(node):
    return json.loads((PILOT/'migration-inputs.json').read_text('utf8'))['pins'][node]


def canonical_java(text, conditional_count):
    # Collapse only the reviewed conditional scaffold. Retain the exact active
    # statements, their indentation and original debug line numbering.
    if not conditional_count:return text
    pattern=r'(?ms)^//\? if >=26\.(?:3|4) \{\n(.*?)^(\*/)?//\?\} else \{\n(.*?)^(\*/)?//\?\}\n'
    def replace(m):
        modern,comment1,legacy,comment2=m.groups()
        if modern.lstrip(' \t').startswith('/*') and comment1 and not legacy.lstrip(' \t').startswith('/*') and not comment2:
            selected=legacy
        elif legacy.lstrip(' \t').startswith('/*') and comment2 and not modern.lstrip(' \t').startswith('/*') and not comment1:
            selected=modern
        else:raise ValueError('Ambiguous generated NeoForge API block')
        if not selected.endswith('\n') or any(x in selected for x in ('//?','/*','*/')):
            raise ValueError('Unexpected selected source')
        return selected
    result,count=re.subn(pattern,replace,text)
    if count!=conditional_count or '//? if' in result:raise ValueError('Generated conditional scope changed')
    return result


def unpack(node, out, migrate):
    meta=matrix()['nodes'][node]; commit=meta['commit']
    # Only archived tracked files; never read or mutate a version worktree.
    if out.exists():raise FileExistsError(f'Fresh output path required: {out}')
    out.mkdir(parents=True)
    archive=out.parent/(out.name+'.git.zip')
    with archive.open('xb') as f:
        # Keep a failed newly-created archive for diagnosis.
        subprocess.run(['git','-C',str(REPO),'archive','--format=zip',commit],stdout=f,check=True)
    try:
        with zipfile.ZipFile(archive) as z:
            for name in z.namelist():
                path=Path(name)
                if path.is_absolute() or '..' in path.parts:raise ValueError(name)
            z.extractall(out)
    finally:
        archive.unlink()
    if not migrate:return out
    shared=PILOT/JAVA;export=PILOT/'versions'/node/'build/smartclean-export'
    expected=set(map(Path,pins(node))); selected={p.relative_to(export) for p in export.rglob('*.java')}
    if selected!=expected or expected!={p.relative_to(shared) for p in shared.rglob('*.java')}:
        raise ValueError(f'{node}: generated scope changed: {selected^expected}')
    for path in expected:
        old=out/JAVA/path; source=old.read_text('utf8')
        if sha(source.encode())!=pins(node)[path.as_posix()]:
            raise ValueError(f'{node}: unreviewed source change to {path}')
        active=canonical_java((export/path).read_text('utf8'),json.loads((PILOT/'migration-inputs.json').read_text('utf8'))['conditionalBlocks'].get(path.as_posix(),0))
        if active!=source:raise ValueError(f'{node}: generated source differs from reviewed baseline: {path}')
        old.write_bytes(active.encode('utf8')) # actual selected exported code
    return out


def zip_without_dos_timestamps(path):
    # Strictly parse both ZIP local and central headers. Mask only their two
    # DOS time/date fields (four bytes each), not any compressed payload.
    data=bytearray(path.read_bytes())
    with zipfile.ZipFile(path) as z:
        for entry in z.infolist():
            off=entry.header_offset
            if data[off:off+4]!=b'PK\x03\x04':raise ValueError('Invalid local ZIP header')
            data[off+10:off+14]=b'\x00'*4
        off=z.start_dir
        for entry in z.infolist():
            if data[off:off+4]!=b'PK\x01\x02':raise ValueError('Invalid central ZIP header')
            data[off+12:off+16]=b'\x00'*4
            name,extra,comment=struct.unpack_from('<HHH',data,off+28)
            off+=46+name+extra+comment
    return data


def compare(candidate, baseline):
    def entries(path):
        with zipfile.ZipFile(path) as z:
            filenames=[x.filename for x in z.infolist() if not x.is_dir()]
            if len(filenames)!=len(set(filenames)):raise ValueError('Duplicate JAR entry')
            return {n:sha(z.read(n)) for n in filenames}
    if candidate.resolve()==baseline.resolve():raise ValueError('Expected independent baseline')
    a,b=entries(candidate),entries(baseline)
    changed=sorted(k for k in a.keys()&b.keys() if a[k]!=b[k])
    added=sorted(a.keys()-b);removed=sorted(b.keys()-a)
    # Historical packaged JSON resources used LF while archived tracked
    # resources contain CRLF. Compare exact normalized bytes, not merely
    # parsed JSON, and permit no class/metadata/resource-content change.
    line_only=[]
    with zipfile.ZipFile(candidate) as ca,zipfile.ZipFile(baseline) as ba:
        for n in changed:
            if n.endswith('.json'):
                x,y=ca.read(n),ba.read(n)
                if x.replace(b'\r\n',b'\n')==y.replace(b'\r\n',b'\n'):line_only.append(n)
        ad={e.filename for e in ca.infolist() if e.is_dir()}
        bd={e.filename for e in ba.infolist() if e.is_dir()}
    return {'candidateSha256':sha(candidate.read_bytes()),'baselineSha256':sha(baseline.read_bytes()),
            'classes':sum(k.endswith('.class') for k in a),'entries':len(a),'added':added,'removed':removed,'changed':changed,
            'contentParity':not(added or removed or changed),
            'resourceLineEndingOnly':line_only,'directoryEntriesAdded':sorted(ad-bd),'directoryEntriesRemoved':sorted(bd-ad),
            'newlineNormalizedParity':not(added or removed or set(changed)-set(line_only)),
            'zipEqualAfterDosTimestamps':zip_without_dos_timestamps(candidate)==zip_without_dos_timestamps(baseline)}


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('targets',nargs='*')
    p.add_argument('--matrix',action='store_true'); p.add_argument('--offline',action='store_true')
    p.add_argument('--baseline-dir',type=Path,help='Directory containing independently frozen 1.0.12 JARs')
    p.add_argument('--output',default='candidate',help='Fresh subdirectory name under build/targets')
    for j in (17,21,25):p.add_argument(f'--java{j}',default=os.getenv(f'JAVA{j}_HOME'))
    args=p.parse_args()
    if args.matrix:print(json.dumps(matrix(),indent=2));return
    target=args.targets or TARGETS
    if any(n not in TARGETS for n in target) or len(target)!=len(set(target)):p.error('Select unique supported NeoForge nodes')
    if not re.fullmatch(r'[a-zA-Z0-9_-]+',args.output):p.error('Simple local output name required')
    gradle(PILOT,args.java25,[f':{n}:exportSmartClean' for n in target],args.offline)
    qa=PILOT/'build/qa';qa.mkdir(parents=True,exist_ok=True)
    for n in target:
        stage=unpack(n,PILOT/'build/targets'/args.output/n,True)
        gradle(stage,args.java21,['build','--no-build-cache'],args.offline)
        if args.baseline_dir:
            files=list((stage/'build/libs').glob('smartclean-*-1.0.12.jar'))
            if len(files)!=1: raise ValueError(f'{n}: unexpected jars {files}')
            r=compare(files[0],args.baseline_dir/files[0].name)
            (qa/(args.output+'-'+n+'.json')).write_text(json.dumps(r,indent=2),'utf8')
            if not r['newlineNormalizedParity']:raise ValueError(r)
            print(n,'PARITY',r,flush=True)

if __name__=='__main__':main()
