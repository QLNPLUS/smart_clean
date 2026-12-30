import json,tempfile,unittest,zipfile
from pathlib import Path
import build


class NeoLater(unittest.TestCase):
    def test_pinned_versions_and_scope(self):
        nodes=build.matrix()['nodes'];self.assertEqual(len(nodes),9)
        self.assertEqual([nodes[n]['loaderVersion'] for n in build.TARGETS],['26.2.0.95','26.3.0.118','26.4.1.3-beta'])
        self.assertEqual([nodes[n]['gradle'] for n in build.TARGETS],['8.14.2','8.14.2','8.14.2'])
        self.assertEqual([nodes[n]['java'] for n in build.TARGETS],[25,25,25])
        self.assertEqual(sum(n['modVersion']=='1.0.12' for n in nodes.values()),3)
        for n in build.TARGETS:
            self.assertEqual(len(build.pins(n)),13);self.assertEqual(nodes[n]['modVersion'],'1.0.12')
            for p,h in build.pins(n).items():
                old=build.git('show',nodes[n]['commit']+':src/main/java/'+p).decode('utf8').replace('\r\n','\n')
                self.assertEqual(build.sha(old.encode()),h)
        changes={p for p,h in build.pins(build.TARGETS[0]).items() if any(h!=build.pins(n)[p] for n in build.TARGETS[1:])}
        blocks=json.loads((build.PILOT/'migration-inputs.json').read_text('utf8'))['conditionalBlocks']
        self.assertEqual(changes,set(blocks));self.assertEqual(sum(blocks.values()),12)
    def test_condition_selects_active_java(self):
        old='    ResourceLocation id = idOf(stack);\n';new='    Identifier id = idOf(stack);\n'
        a='//? if >=26.4 {\n/*'+new+'*///?} else {\n'+old+'//?}\n'
        b='//? if >=26.4 {\n'+new+'//?} else {\n    /*'+old.lstrip()+'*///?}\n'
        self.assertEqual(build.canonical_java(a,1),old);self.assertEqual(build.canonical_java(b,1),new)
        with self.assertRaises(ValueError):build.canonical_java(a.replace('/*',''),1)
        with self.assertRaises(ValueError):build.canonical_java(a,2)
    def test_zip_timestamp_comparison(self):
        with tempfile.TemporaryDirectory() as d:
            a,b=Path(d)/'a.jar',Path(d)/'b.jar'
            def jar(p,date,body=b'original',resource=True):
                with zipfile.ZipFile(p,'w') as z:
                    z.writestr(zipfile.ZipInfo('Example.class',date),body)
                    if resource:z.writestr(zipfile.ZipInfo('lang.json',date),b'{}')
            jar(a,(2026,1,1,0,0,0));jar(b,(2026,2,1,0,0,0))
            r=build.compare(b,a);self.assertTrue(r['contentParity']);self.assertTrue(r['zipEqualAfterDosTimestamps'])
            self.assertNotEqual(r['candidateSha256'],r['baselineSha256'])
            jar(b,(2026,2,1,0,0,0),body=b'changed',resource=False)
            r=build.compare(b,a);self.assertFalse(r['contentParity']);self.assertFalse(r['zipEqualAfterDosTimestamps'])
            self.assertEqual(r['changed'],['Example.class']);self.assertEqual(r['removed'],['lang.json']);self.assertFalse(r['newlineNormalizedParity'])
            with self.assertRaises(ValueError):build.compare(a,a)
    def test_only_json_crlf_equivalent(self):
        with tempfile.TemporaryDirectory() as d:
            a,b=Path(d)/'a.jar',Path(d)/'b.jar'
            with zipfile.ZipFile(a,'w') as z:z.writestr('lang.json',b'{\n}');z.writestr('meta.toml',b'x=1\n')
            with zipfile.ZipFile(b,'w') as z:z.writestr('lang.json',b'{\r\n}');z.writestr('meta.toml',b'x=1\n')
            r=build.compare(a,b);self.assertFalse(r['contentParity']);self.assertTrue(r['newlineNormalizedParity']);self.assertEqual(r['resourceLineEndingOnly'],['lang.json'])
            with zipfile.ZipFile(b,'w') as z:z.writestr('lang.json',b'{\r\n}');z.writestr('meta.toml',b'x=1\r\n')
            self.assertFalse(build.compare(a,b)['newlineNormalizedParity'])

if __name__=='__main__':unittest.main()
