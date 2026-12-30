# SmartClean: two-version Stonecutter migration experiment

This is deliberately an isolated experiment, not a new release or a replacement of the nine source branches. The recorded branch index is `targets.json`. It separates the six version 1.0.13 targets from three 1.0.12 targets. The historical branch `mc/26.4-neoforge` is MC 26.4.1.

Both experimental targets use Fabric Loader 0.16.14, Loom 1.7.4, official Mojang mappings and native wrappers Gradle 8.8. They remain Java 17 (1.20.1) and Java 21 (1.21.1). The isolated Stonecutter generator is pinned to version 0.10.2, Gradle 9.8.0, Java 25. These requirements do not change the game runtime or the published build.

The experiment makes one editable shared source set of 12 classes, totaling 1,795 original lines per node: command handling, config, cleanup service/events, compression, storage/menu, TrashBagItem and optional BusinessNotice/MessageUtil sender. Eleven files were identical. In the twelfth, TrashStore, one comparison uses the actual version's NBT-tags vs DataComponents ItemStack API. No logic, collection intervals, user settings, public formats, cache behavior, item selection, translations, assets or network adapter are changed.

## Reproduce

From here, with Python 3.9+, Git objects for both pinned commits (fetch the official Fabric version branches if your clone used `--single-branch`), and `JAVA17_HOME`, `JAVA21_HOME`, `JAVA25_HOME`:

```sh
python -B -m unittest test_build
python -B build.py --matrix
python -B build.py --offline --baseline-dir /independent/verified-jars
python -B build.py 1.21.1-fabric --output second --offline
```

The script archives only the pinned Git snapshots into a fresh ignored build directory. It never switches an existing worktree or reads its local edits. Stonecutter exports the selected sources, the manifest checks the exact original source hashes, and the generated files are checked for the reviewed scope. For the sole TrashStore conditional, the tool collapses the preprocessing scaffold to the originally numbered line, preserving the selected statement exactly (no replacing from the baseline). This keeps Java debug line numbers stable; all other source remains untouched. The original loader project then builds with its own wrapper. Add `--baseline-dir` for byte/content comparison, and use a new `--output` name on each run.

The strict source-equality guard intentionally rejects future behavior changes until the branch snapshots and migration have been reviewed together. Once the full product structure moves into a common workspace, ordinary shared-source edits should not require matching duplicate branch files. For this stage, retaining pinned source history is more important than creating a second unofficial product source tree.

## Next stage

First prove the other loader families on their **actual released branch versions**. The NeoForge 26.x variants include changes in rendering, commands and versioned mappings; the 1.19.2 Forge toolchain is older. Do not use Fabric's JDK or plugin profile for them. Extract only coherent identical/common logic, keep platform adapters in their own areas, and verify exact artifacts before changing source-of-truth. Use Minecraft **and loader** as the join key for optional Bubble and other Mod integrations. Do not advertise the remaining seven nodes as Stonecutter-migrated or change their version numbers.

Only after reviewing a migration plan with the owner should the common source workspace replace the independent branch structure. No old branch is deleted or force-pushed.


The read-only snapshot shows 12 byte-identical common Java files across Forge 1.19.2/1.20.1, eight across NeoForge 1.21.1/26.1.2, and six across NeoForge 26.1.2/26.2/26.3/26.4.1. Across all nine, only MessageUtil currently matches byte-for-byte; cross-family sharing should not precede the adapter design. The older 26.2, 26.3 and 26.4 branches are still SmartClean 1.0.12, so a preliminary notification-version audit is required before mixing them with 1.0.13.


## Verification of this experiment

Both ordinary production JARs were rebuilt from freshly archived commits with the Gradle build cache disabled. Both match **the entire frozen 1.0.13 archives byte-for-byte**, including every class, resource and manifest entry (1.20.1: 19 classes, 29 entries; 1.21.1: 21 classes, 31 entries). The SHA-256 values are:

- 1.20.1 Fabric: `adbb32c742309ed34923f2a2442501166284936cc2e2059bd7323cb1f296355b`
- 1.21.1 Fabric: `35aa5645eb8550ab3c1caf2939c107699efbc064e3391c1decc0038fabc73bba`

Five real local dedicated-server and GPU-client sessions passed: each version with and without optional Bubble Anyway 1.8.0, plus 1.21.1 with its notification option disabled using its actual flat `notices.enabled=false` config key. Both use Fabric Loader 0.16.14 with the declared Fabric API. Tests collect a real two-item stack, verify the empty-collect branch, and let the actual server countdown and timed collection run. Recycle-bin totals rise from zero to two to four, confirming game state rather than just rendered message strings. Native status always remains in chat. Enabled business notices render in Bubble with no duplicate native presentation. Absent or disabled Bubble retains native command chat and timed ActionBar. Five 2560x1440 gameplay captures and the build/branch hash receipts were retained locally. These are targeted smoke scenarios, not tests of every cleanup, compression or paging permutation; the production artifacts are unchanged.

All nine official branches and their local HEADs were independently rechecked; the pre-existing five modified build files and two untracked files remained byte-identical. This experiment is a source-consolidation proof, not an installed replacement of those branches.
