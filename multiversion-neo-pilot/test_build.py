import json,tempfile,unittest,zipfile
from pathlib import Path
import build


class NeoPair(unittest.TestCase):
    def test_pinned_versions_and_scope(self):
        nodes=build.matrix()['nodes'];self.assertEqual(len(nodes),9)
        self.assertEqual([nodes[n]['loaderVersion'] for n in build.TARGETS],['21.1.209','26.1.2.114'])
        self.assertEqual([nodes[n]['gradle'] for n in build.TARGETS],['8.14.2','8.14.2'])
        self.assertEqual([nodes[n]['java'] for n in build.TARGETS],[21,25])
        self.assertEqual(sum(n['modVersion']=='1.0.12' for n in nodes.values()),3)
        for n in build.TARGETS:
            self.assertEqual(len(build.pins(n)),12);self.assertEqual(nodes[n]['modVersion'],'1.0.13')
            for p,h in build.pins(n).items():
                old=build.git('show',nodes[n]['commit']+':src/main/java/'+p).decode('utf8').replace('\r\n','\n')
                self.assertEqual(build.sha(old.encode()),h)
        changes={p for p,h in build.pins(build.TARGETS[0]).items() if h!=build.pins(build.TARGETS[1])[p]}
        blocks=json.loads((build.PILOT/'migration-inputs.json').read_text('utf8'))['conditionalBlocks']
        self.assertEqual(changes,set(blocks));self.assertEqual(sum(blocks.values()),25)
    def test_condition_selects_active_java(self):
        old='    ResourceLocation id = idOf(stack);\n';new='    Identifier id = idOf(stack);\n'
        a='//? if >=26.1 {\n/*'+new+'*///?} else {\n'+old+'//?}\n'
        b='//? if >=26.1 {\n'+new+'//?} else {\n    /*'+old.lstrip()+'*///?}\n'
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
            self.assertEqual(r['changed'],['Example.class']);self.assertEqual(r['removed'],['lang.json'])
            with self.assertRaises(ValueError):build.compare(a,a)

if __name__=='__main__':unittest.main()
