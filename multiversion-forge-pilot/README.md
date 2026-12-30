# SmartClean: Forge pair source-consolidation pilot

This isolated next stage follows the [Fabric pair](../multiversion-pilot/README.md) on the same experiment history. Neither this stage nor the Fabric proof replaces the nine official per-version branches or their main index. There are no uploads or release tasks.

| MC target | Forge compile dependency | ForgeGradle | Native wrapper | JDK |
| --- | --- | --- | --- | --- |
| 1.19.2 | 43.4.0 | 5.1.77 | 7.6 | 17 |
| 1.20.1 | 47.3.0 | 6.0.54 | 8.8 | 17 |

Both are SmartClean 1.0.13. Stonecutter 0.10.2 uses the separately pinned Gradle 9.8.0 and JDK 25 exclusively for generation. It does not require a product loader/toolchain upgrade.

This module shares 16 of 18 source files, or 2,074 original 1.19.2 lines. Twelve files are identical across the pair. Four contain 17 small Minecraft API transitions: component vs supplier command feedback, entity level field vs accessor, slot writing and copying a selected item count. The native TrashScreen rendering and initialization/loader lifecycle remain their own version adapters. All common source is checked against both pinned source trees; neither original project nor user-local changes are read into the build.

## Reproduce

Use Git objects of the two pinned official commits in `targets.json`. With Python 3.9+, `JAVA17_HOME` and `JAVA25_HOME`:

```sh
python -B -m unittest test_build
python -B build.py --matrix
python -B build.py --offline --baseline-dir /independent/verified-jars
python -B build.py 1.19.2-forge --output another-run --offline
```

Fresh staged builds are under `build/targets/<output>/<node>/` and QA under `build/qa/`. Generated scope must equal the reviewed manifest. The condition scaffolding is collapsed to the original selected lines to preserve release debug line numbering, and every exported source must equal its reviewed original version. Each ordinary loader wrapper compiles it with the build cache disabled. The strict experimental parity guard intentionally rejects behavior changes until the per-version source snapshots and migration are reviewed; a mature consolidated workspace should permit normal shared code updates.

## Artifact comparison

A separate unmodified cold rebuild of each official commit was compared as another independent control. The two Forge packages legitimately contain a build wall-clock timestamp in the manifest. The verifier recognizes only that exact field. It also recognizes the compiler-generated pattern-match temporary debug name in one known unchanged class, `SCNetwork$PageRequest`. The complete `javap -v -p` output must match after removing only the archive path/time/hash header and the two exact debug-name occurrences (UTF8 constant and LocalVariableTable row). Instructions, constant pool entries, descriptors, fields, methods, attributes and debug locations otherwise must match. Arbitrary class, code, resource, metadata, or extra-entry differences fail the build verification. The unmodified cold controls confirm the same code as the frozen artifacts.

## Roadmap

The official version graph is still the nine-node graph in the Fabric pilot snapshot. After the two same-platform experiments, use three source groups (Forge, Fabric, NeoForge) and extract only coherent cross-group logic. Keep mappings/lifecycle/renderers and incompatible network APIs in explicit adapters instead of piling every version difference into a single Java file.

NeoForge 1.21.1 and 26.1.2 are already SmartClean 1.0.13 and have eight exactly identical classes. NeoForge 26.2, 26.3 and 26.4.1 remain 1.0.12; they require a separately reviewed notification-feature/version migration before consolidating the 26.x group against the latest version. It is not part of this refactor to bump or publish those versions.

Test each new group independently against exact pinned artifacts, then design and approve the source-of-truth move while preserving old branch history. Do not merge these opt-in proofs into the documentation index as if all nine product builds were consolidated.
