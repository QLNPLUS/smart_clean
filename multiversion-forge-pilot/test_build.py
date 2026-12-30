import json,unittest,tempfile,zipfile
from pathlib import Path
import build


class ForgePair(unittest.TestCase):
    def test_matrix_and_pins(self):
        nodes=build.matrix()['nodes']; self.assertEqual(len(nodes),9)
        self.assertEqual(nodes['1.19.2-forge']['loaderVersion'],'43.4.0')
        self.assertEqual(nodes['1.20.1-forge']['loaderVersion'],'47.3.0')
        self.assertEqual([nodes[n]['gradle'] for n in build.TARGETS],['7.6','8.8'])
        for n in build.TARGETS:
            self.assertEqual(nodes[n]['modVersion'],'1.0.13')
            self.assertEqual(len(build.pins(n)),16)
            for doc,h in build.pins(n).items():
                old=build.git('show',nodes[n]['commit']+':src/main/java/'+doc).decode('utf8').replace('\r\n','\n')
                self.assertEqual(build.sha(old.encode()),h)
        changed={p for p,h in build.pins(build.TARGETS[0]).items() if h!=build.pins(build.TARGETS[1])[p]}
        blocks=json.loads((build.PILOT/'migration-inputs.json').read_text('utf8'))['conditionalBlocks']
        self.assertEqual(changed,set(blocks));self.assertEqual(sum(blocks.values()),17)
    def test_conditional_shape(self):
        old='        src.sendSuccess(message, false);\n'
        modern='        src.sendSuccess(() -> message, false);\n'
        a='        //? if >=1.20.1 {\n        /*'+modern.lstrip()+'        *///?} else {\n'+old+'        //?}\n'
        b='        //? if >=1.20.1 {\n'+modern+'        //?} else {\n        /*'+old.lstrip()+'        *///?}\n'
        self.assertEqual(build.canonical_java(a,1),old);self.assertEqual(build.canonical_java(b,1),modern)
        with self.assertRaises(ValueError):build.canonical_java(a.replace('/*',''),1)
        with self.assertRaises(ValueError):build.canonical_java(a,2)
    def test_manifest_comparison_is_narrow(self):
        def jar(p,stamp,other='1',classdata='a',asset=True):
            with zipfile.ZipFile(p,'w') as z:
                z.writestr('META-INF/MANIFEST.MF',f'Manifest-Version: 1.0\r\nImplementation-Timestamp: {stamp}\r\nOther: {other}\r\n')
                z.writestr('NotAllowed.class',classdata)
                if asset:z.writestr('lang.json','{}')
        with tempfile.TemporaryDirectory() as d:
            a,b=Path(d)/'a.jar',Path(d)/'b.jar'
            old,new='2026-01-01T10:11:12+0800','2026-02-01T03:04:05+0800'
            jar(a,old);jar(b,new)
            r=build.compare(b,a);self.assertTrue(r['contentParity']);self.assertEqual(r['manifestFieldsChanged'],['Implementation-Timestamp'])
            jar(b,new,other='2');self.assertFalse(build.compare(b,a)['contentParity'])
            jar(b,new,classdata='b',asset=False);r=build.compare(b,a)
            self.assertFalse(r['contentParity']);self.assertEqual(r['changed'],['NotAllowed.class']);self.assertEqual(r['removed'],['lang.json'])
            self.assertFalse(build.javap_debug_parity(b,a,'NotAllowed.class','invalid-jdk'))
            with self.assertRaises(ValueError):build.compare(a,a)

if __name__=='__main__':unittest.main()
