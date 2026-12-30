# SmartClean: NeoForge 1.0.13 pair experiment

Continuation of the independent [Fabric](../multiversion-pilot/README.md) and [Forge](../multiversion-forge-pilot/README.md) proofs. The official source-of-truth branches remain unchanged. This stage does not assume that all NeoForge versions have the same game APIs or SmartClean features.

| Target | NeoForge dependency | ModDevGradle | Native Gradle | Java |
| --- | --- | --- | --- | --- |
| Minecraft 1.21.1 | 21.1.209 | 2.0.144 | 8.14.2 | 21 |
| Minecraft 26.1.2 | 26.1.2.114 | 2.0.148 | 8.14.2 | 25 |

Both product inputs are SmartClean 1.0.13. Stonecutter 0.10.2 uses its own pinned Gradle 9.8.0/JDK25 only for generation. Twelve of eighteen files use one shared source set (1,624 original lines): eight byte-identical files and four with 25 narrowly scoped API transitions. Most are the renamed ResourceLocation/Identifier APIs, permission checks, level height/client-side accessors and registry value lookups. The actual trash item registration, rendering, network and menu-facing platform adapters remain owned by their native projects.

The strict pilot guard checks the exact source hashes of both archived Git snapshots. It removes only conditional scaffolding after Stonecutter selects the appropriate branch, retaining the active statement(s), original indentation and line numbers. No code, product version, item cleanup timing, recycle-bin state, translation or configuration schema is changed. One input intentionally retains its original 26.x storage return form. Both wrappers then build with their original loader dependencies and Gradle build caching disabled.

## Reproduce

Provide the pinned Git commits, Python 3.9+, `JAVA21_HOME` and `JAVA25_HOME`:

```sh
python -B -m unittest test_build
python -B build.py --matrix
python -B build.py --offline --baseline-dir /independent/verified-jars
python -B build.py 26.1.2-neoforge --offline --output another-run
```

The build materializes only tracked files into a new ignored output location. No existing version worktree is switched, patched or used as an editable build input. Exact JAR entry comparison includes all classes, resources and manifests. An additional ZIP audit zeros *only* the four DOS date/time bytes in each local and central file header and compares the entire archive, including the compressed payloads and other metadata. A whole-archive checksum alone must not be mistaken for behavioral change due to build timestamps.

## Actual optional compatibility

The compile target and a particular optional mod's runtime minimum are separate facts. Bubble Anyway 1.8.0 requires NeoForge **21.1.248 or newer** on MC 1.21.1; native SmartClean can build against and use 21.1.209. The corresponding Bubble 26.1.2 file requires 26.1.2.84 or newer; SmartClean uses 26.1.2.114. Do not override these ranges or advertise 21.1.209 plus Bubble as a supported installation. The optional matching Sightplane UI Library is considered only on Minecraft 1.21.1, not 26.1.2.

## Remaining three targets

Minecraft 26.2 (26.2.0.95), 26.3 (26.3.0.118) and 26.4.1 (26.4.1.3-beta) are still SmartClean 1.0.12 with distinct click handling/permission API transitions and **without** the newer BusinessNotice marker. Keep their first source-consolidation parity tests at 1.0.12; use separately verified baseline builds of exactly those refs, and test native notifications. A read-only comparison of those three 1.0.12 refs identifies eight identical Java files (1,200 lines), including the collection service, item registration, storage, compression and native message formatting. Another five classes (SCConfig, SCCommands, TrashBagItem, TrashMenu and TrashSlot) differ by at most 1-7 lines each across the three snapshots; these give a reasonable initial potential shared set of 13 classes and 1,879 original lines. The entry point, SCClient, screen and networking adapters should stay in the version-specific source until independently verified. No corresponding Bubble 26.2–26.4.1 artifact exists in the validated compatibility matrix. Moving their product version and marker support to 1.0.13 is a separate behavior/version change, not a build-system refactor. Preserve historical refs and validate a coherent complete workspace design before moving the source-of-truth away from the current branches.

## Verified results

Both cold migrated builds and independently regenerated untouched control builds pass. Across both MC versions, all 40 class entries and 60 total non-directory JAR entries are byte-identical to their pinned SmartClean 1.0.13 reference. The complete compressed ZIP archives match after masking only DOS date/time fields, including every manifest/resource and entry header beyond those timestamps.

| Minecraft | Runtime loader | Bubble installed/enabled | Actual dedicated + GPU client |
| --- | --- | --- | --- |
| 1.21.1 | 21.1.209 | Absent | Pass: native chat and action bar |
| 1.21.1 | 21.1.248 | Enabled | Pass: real cleanup & countdown bubbles |
| 1.21.1 | 21.1.248 | Disabled | Pass: native chat and action bar |
| 26.1.2 | 26.1.2.114 | Absent | Pass: native chat and action bar |
| 26.1.2 | 26.1.2.114 | Enabled | Pass: real cleanup & countdown bubbles |
| 26.1.2 | 26.1.2.114 | Disabled | Pass: native chat and action bar |

Each run verifies native status (initially 0 items), actual manual collection of a two-item entity (storage 2), manual empty response, countdown at 3 seconds and timed collection of another two-item entity (storage 4), plus a genuine 2560x1440 client frame. Optional modes do not consume or obscure native status.

On Minecraft 1.21.1, the additional styled-runtime sample with the current Bubble 1.8.0 SHA-256 beginning 5845fad7 and matching Sightplane UI Lib beginning a423d9a6 fails to finish client resource startup during the test timeout. This is reproduced on the old unchanged SmartClean 1.0.13 JAR as well as the Stonecutter candidate. The exact JAR payloads are identical, but no successful new UI Lib style capture is claimed here. A separately tested earlier Bubble revision is not the same artifact and is not substituted as evidence.

The local archived matrix includes candidate/control SHA-256, native runtime logs, the genuine six screenshots, explicit style limitation and baseline control evidence. No release upload, default branch promotion, or source-of-truth branch rewrite was undertaken.