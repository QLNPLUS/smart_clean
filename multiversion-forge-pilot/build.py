"""Build a SmartClean Forge-only branch migration experiment from pinned Git commits."""
import argparse
from pathlib import Path
import re, subprocess, os, hashlib, json, zipfile

PILOT = Path(__file__).resolve().parent
REPO = PILOT.parent
JAVA = Path('src/main/java')
TARGETS = ('1.19.2-forge', '1.20.1-forge')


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
    # Collapse only the reviewed Stonecutter scaffold to the active line(s),
    # preserving the selected text and original debug line numbering.
    if not conditional_count:return text
    pattern = r'(?ms)^([ ]+)//\? if >=1\.20\.1 \{\n(.*?)^\1(\*/)?//\?\} else \{\n(.*?)^\1(\*/)?//\?\}\n'
    def replace(m):
        indent,modern,first_comment,legacy,second_comment=m.groups()
        modern_inactive=modern.startswith(indent+'/*')
        legacy_inactive=legacy.startswith(indent+'/*')
        if modern_inactive and first_comment and not legacy_inactive and not second_comment:
            active=legacy
        elif legacy_inactive and second_comment and not modern_inactive and not first_comment:
            active=modern
        else:raise ValueError('Ambiguous generated Forge API block')
        if not active.startswith(indent) or not active.endswith('\n') or any(x in active for x in ('//?','/*','*/')):
            raise ValueError('Unexpected active code in reviewed conditional')
        return active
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


def javap_debug_parity(candidate, baseline, entry, java):
    # javac names synthetic pattern-match temporaries from an internal
    # source-position counter. FG5 reobfuscates an unchanged Java 17 class;
    # its debug variable spelling may change with source compilation order.
    # Compare every javap -v line, excluding only archive location/hash/time
    # and the exact synthetic name in the UTF8 constant/local debug row.
    if entry != 'dev/qln/smartclean/net/SCNetwork$PageRequest.class' or java is None:return False
    exe=Path(java)/'bin'/('javap.exe' if os.name=='nt' else 'javap')
    clazz=entry.removesuffix('.class').replace('/','.')
    def canonical(jar):
        out=subprocess.check_output([str(exe),'-classpath',str(jar),'-v','-p',clazz],env={**os.environ,'JAVA_TOOL_OPTIONS':'-Dfile.encoding=UTF-8 -Duser.language=en -Duser.country=US'},encoding='utf8')
        l=out.splitlines()
        if not (l[0].startswith('Classfile ') and l[1].strip().startswith('Last modified') and l[2].strip().startswith('SHA-256 checksum ')):raise ValueError('Unexpected javap header')
        out='\n'.join(l[3:])
        out,count=re.subn(r'(?m)^( +#\d+ = Utf8 +)patt\d+\$temp$',r'\1pattN$temp',out)
        out,rows=re.subn(r'(?m)^( +\d+ +\d+ +\d+ +)patt\d+\$temp( +L[^;]+;)$',r'\1pattN$temp\2',out)
        if count!=1 or rows!=1:raise ValueError('Unexpected synthetic pattern variable scope')
        return out
    return canonical(candidate)==canonical(baseline)


def compare(candidate, baseline, java=None):
    def entries(path):
        with zipfile.ZipFile(path) as z:
            filenames=[x.filename for x in z.infolist() if not x.is_dir()]
            if len(filenames)!=len(set(filenames)):raise ValueError('Duplicate JAR entry')
            return {n:z.read(n) for n in filenames}
    if candidate.resolve()==baseline.resolve():raise ValueError('Expected independent baseline')
    a,b=entries(candidate),entries(baseline)
    changed=sorted(k for k in a.keys()&b.keys() if a[k]!=b[k])
    manifest_changes=[]
    mf='META-INF/MANIFEST.MF'
    if mf in changed:
        time=rb'(?m)^Implementation-Timestamp: [0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9:]{8}[+-][0-9]{4}\r?$'
        if all(len(re.findall(time,blob[mf]))==1 for blob in (a,b)) and re.sub(time,b'',a[mf])==re.sub(time,b'',b[mf]):
            changed.remove(mf);manifest_changes.append('Implementation-Timestamp')
    debug_changes=[entry for entry in changed if javap_debug_parity(candidate,baseline,entry,java)]
    for entry in debug_changes:changed.remove(entry)
    added=sorted(a.keys()-b);removed=sorted(b.keys()-a)
    return {'candidateSha256':sha(candidate.read_bytes()),'baselineSha256':sha(baseline.read_bytes()),
            'classes':sum(k.endswith('.class') for k in a),'entries':len(a),'added':added,'removed':removed,'changed':changed,
            'manifestFieldsChanged':manifest_changes,'syntheticDebugNameChanges':debug_changes,'contentParity':not(added or removed or changed)}


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('targets',nargs='*')
    p.add_argument('--matrix',action='store_true'); p.add_argument('--offline',action='store_true')
    p.add_argument('--baseline-dir',type=Path,help='Directory containing independently frozen 1.0.13 JARs')
    p.add_argument('--output',default='candidate',help='Fresh subdirectory name under build/targets')
    for j in (17,21,25):p.add_argument(f'--java{j}',default=os.getenv(f'JAVA{j}_HOME'))
    args=p.parse_args()
    if args.matrix:print(json.dumps(matrix(),indent=2));return
    target=args.targets or TARGETS
    if any(n not in TARGETS for n in target) or len(target)!=len(set(target)):p.error('Select unique supported Forge nodes')
    if not re.fullmatch(r'[a-zA-Z0-9_-]+',args.output):p.error('Simple local output name required')
    gradle(PILOT,args.java25,[f':{n}:exportSmartClean' for n in target],args.offline)
    qa=PILOT/'build/qa';qa.mkdir(parents=True,exist_ok=True)
    for n in target:
        stage=unpack(n,PILOT/'build/targets'/args.output/n,True)
        gradle(stage,getattr(args,'java'+str(matrix()['nodes'][n]['java'])),['build','--no-build-cache'],args.offline)
        if args.baseline_dir:
            files=list((stage/'build/libs').glob('smartclean-*-1.0.13.jar'))
            if len(files)!=1: raise ValueError(f'{n}: unexpected jars {files}')
            r=compare(files[0],args.baseline_dir/files[0].name,args.java17)
            (qa/(args.output+'-'+n+'.json')).write_text(json.dumps(r,indent=2),'utf8')
            if not r['contentParity']:raise ValueError(r)
            print(n,'PARITY',r,flush=True)

if __name__=='__main__':main()
