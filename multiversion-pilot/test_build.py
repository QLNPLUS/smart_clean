import json,unittest,tempfile,zipfile
from pathlib import Path
import build


class FabricPair(unittest.TestCase):
    def test_matrix(self):
        nodes=build.matrix()['nodes'];self.assertEqual(len(nodes),9)
        self.assertEqual(sum(n['modVersion']=='1.0.13' for n in nodes.values()),6)
        self.assertEqual(sum(n['modVersion']=='1.0.12' for n in nodes.values()),3)
        self.assertEqual(nodes['26.4-neoforge']['mc'],'26.4.1')
        self.assertEqual({nodes[n]['loaderVersion'] for n in build.TARGETS},{'0.16.14'})
    def test_pin_scope_and_identity(self):
        for n in build.TARGETS:
            self.assertEqual(len(build.pins(n)),12)
            commit=build.matrix()['nodes'][n]['commit']
            for doc,h in build.pins(n).items():
                old=build.git('show',commit+':src/main/java/'+doc).decode('utf8').replace('\r\n','\n')
                self.assertEqual(build.sha(old.encode()),h)
        self.assertEqual({p for p in build.pins(build.TARGETS[0]) if build.pins(build.TARGETS[0])[p]!=build.pins(build.TARGETS[1])[p]}, {build.TRASH_STORE.as_posix()})
    def test_conditional_active_code(self):
        line='                if (current.isEmpty() || !ItemStack.isSameItemSameTags(current, remainder)) continue;\n'
        source=('                //? if >=1.21 {\n                /*'+line.lstrip().replace('isSameItemSameTags','isSameItemSameComponents')+'                *///?} else {\n'+line+'                //?}\n')
        self.assertEqual(build.canonical_java(source,True),line)
        with self.assertRaises(ValueError):build.canonical_java(source.replace('/*',''),True)
        with self.assertRaises(ValueError):build.canonical_java(source.replace('isSameItemSameTags','different'),True)
    def test_compare_fails_on_changed_class_and_removed_resource(self):
        with tempfile.TemporaryDirectory() as d:
            a,b=Path(d)/'a.jar',Path(d)/'b.jar'
            with zipfile.ZipFile(a,'w') as z:z.writestr('Thing.class','a');z.writestr('asset.txt','asset')
            with zipfile.ZipFile(b,'w') as z:z.writestr('Thing.class','b')
            r=build.compare(b,a);self.assertFalse(r['contentParity'])
            self.assertEqual(r['changed'],['Thing.class']);self.assertEqual(r['removed'],['asset.txt'])
            with self.assertRaises(ValueError):build.compare(a,a)

if __name__=='__main__':unittest.main()
