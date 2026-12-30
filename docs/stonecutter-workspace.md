# SmartClean unified workspace: architecture and migration boundary

This is an isolated candidate from the previous index-only main `8e48c26e1d825c1a94da6f5fa4ce1aa17ff2469e`. No old branch history has been rewritten. The approved phased experiments proved the source and artifact equivalence of all nine branches before consolidating the tracked source. The four family source sets preserve actual loader/API and release-feature boundaries instead of introducing a single preprocessor-heavy source file.

| Family | Reviewed source | Nodes | Shared Java |
| --- | --- | --- | --- |
| Fabric 1.0.13 | [85e56a0](https://github.com/QLNPLUS/smart_clean/commit/85e56a05f165ac919e0ce5ef0a67589ac3df0f44) | 1.20.1, 1.21.1 | 12 classes |
| Forge 1.0.13 | [d818501](https://github.com/QLNPLUS/smart_clean/commit/d81850166f07981e8843657b87d359a76c54263b) | 1.19.2, 1.20.1 | 16 classes |
| NeoForge 1.0.13 | [a65fc5e](https://github.com/QLNPLUS/smart_clean/commit/a65fc5e43cd2357aca32a3ad33a2d1caa7a91092) | 1.21.1, 26.1.2 | 12 classes |
| NeoForge 1.0.12 | [70d6ec6](https://github.com/QLNPLUS/smart_clean/commit/70d6ec65384e4c64b7dbd3fd1ed15399dc664cad) | 26.2, 26.3, 26.4.1 | 13 classes |

Every platform folder includes the original native wrapper and source build inputs from its pinned branch except the reviewed shared Java files, now owned by the family's single tracked source set. Platform sourceSets also consume the root-generated family Java. Native assets, dependency descriptors, loader-specific adapters, mod IDs, version ranges, license notices and compiler flags retain original content. Only machine-specific Gradle toolchain paths and root-generated-source wiring are replaced. The root workspace does not execute Git archive, rely on the old branch's worktree, or use `_qa` / external project paths to build.

Root Gradle is one orchestrator with four included Stonecutter builds. Native wrappers remain separate because Gradle 7.6 / 8.8 / 8.14.2 do not all support the modern generator JVM or plugin APIs. Root normalization removes only simple two-arm Stonecutter comment scaffolding from the *already selected* generated Java, preserving exact active code and source line positions; it does not select versions itself, rewrite source, or compare editable production code to frozen legacy hashes. For larger differences use explicit native adapters, not nested conditionals.

The old initial 26.4.1 1.0.12 JAR fails on a dedicated server because the common mod constructor unconditionally loads a client-only registry. Both the earlier source-equivalent candidate and exact historical product reproduced the same FML error. The independently verified [physical-side guard](https://github.com/QLNPLUS/smart_clean/commit/5dc52a8bce47dd7db1556ffd96dd49ccdf7ce99b) changes only SmartClean.class and preserves the actual native client GUI and collection behavior. This remediation belongs in a separate workspace commit, not concealed among source equivalence changes; the original snapshot and source ref remain recoverable.

Earlier actual runtime evidence covered live cleanup/countdown/collection on all version families, both native fallback and applicable optional Bubble behavior. The 26.4.1 fixed product additionally passed 90-slot native menu opening and next/previous pagination; the unfixed historical dedicated product did not. Current Bubble/UI Lib on NeoForge1.21.1 stalled at startup in both candidate and frozen reference, so optional style compatibility is not asserted. No Bubble support is invented for the three 1.0.12 versions.

## Promotion and rollback

1. Commit the source-only workspace materialization with exact legacy source mapping and verify generated sources match initial archived inputs. Apply the 26.4 physical-client guard separately.
2. Build all nine nodes in a genuinely fresh checkout, without relying on legacy refs or QA files. Verify artifact payloads against the previous proven baselines, exact loader/MC/mod version metadata, unchanged notice contract, and the one explicit 26.4 class delta. Keep actual gameplay evidence scoped to the loaded exact product and prior equivalent payload.
3. Validate read-only CI matrix and local release-manifest dry run. No real release/tag/upload is part of this migration.
4. Only after review and explicit confirmation promote the coherent workspace to main. Keep nine old `mc/*` branches and original commit hashes in the matrix; rollback uses their preserved Git history. No force pushes, history rewriting, prior-version deletion, or changes to someone's pre-existing worktree edits.

Future features and fixes belong on verified short-lived branches from the unified source of truth, with tests for impacted nodes and prompt merge once approved. Version advances and releases remain independent decisions. Do not treat the older 1.0.12 train as a 1.0.13 mod simply because all nine can now use one build entry.


## Fresh-workspace verification (2026-12-30)

The tracked feature candidate tested at a49e80e5aece9b92808e8ced2f4721048c50f42c contains the initial materialization (b06d58d500a773e84d35ea14aeb27d38f5af2233), the separately verified 26.4.1 guard (c3ec8c93d556dc18a8c729652bdadd942c563399), and the build-only split of optional dedicated packet verification from normal builds. A standalone single-branch tracked checkout with only the feature ref ran the actual root buildMatrix --offline --no-daemon after clearing native project outputs: nine native builds passed (2m58s). No legacy checkout, archive, separate QA directory, test EULA or world is required to build the normal products.

- **Source**: all 161 target Java files match the reviewed original active code except the precisely isolated 26.4.1 guard. There are now 95 tracked Java files, 53 shared and 42 native adapters, eliminating 66 repeated copies (~41%). Original resources, metadata, native wrappers and loader pins are retained.
- **Artifacts**: 177 class entries and 267 total non-directory JAR entries verified across all nine final products, against both earlier tested candidates and all historical frozen JARs. No added/removed/extraneous content; exact normalized resource bytes, instructions, version metadata and dependency ranges. The only non-feature differences are CRLF/LF text resources, the two Forge build timestamps and three compiler-generated temporary debug variable names against historical reference classes (full classfile and javap audit confirms identical instructions and other attributes). The current 26.2 and 26.3 products match every non-directory entry of their historical originals literally. The 26.4.1 product differs from its historical original literally only in SmartClean.class, the prior dedicated-side remediation.
- **Local publishing dry-run**: all nine exact artifact SHA/size/descriptor plans pass, publicationAllowed=false; static verification confirms the Actions workflow has nine matrix nodes, contents:read permissions, no credentials/publish/tag/release steps. A remote Linux matrix has not been dispatched during this local verification.
- **Actual fresh-product game tests**: all nine current independently built JAR SHAs were loaded in real standalone dedicated and GPU client sessions, with 0→2→4 stored items, manual/empty cleanup notices, real 3-second countdown and automatic collection. The oldest/newest loader lines and the separate 26.4.1 side guard are exercised without relying on previous raw-payload-different test outputs. The three later NeoForge 1.0.12 sessions also open the 90-slot native recycle menu and use actual version-native page clicks to confirm page 0→1→0, visible items 4→0→4.

| Target | Current exact runtime route |
| --- | --- |
| Forge 1.19.2 | Bubble enabled; native status preserved |
| Fabric 1.20.1 | Bubble enabled; native status preserved |
| Forge 1.20.1 | Bubble installed, disabled; native chat/actionbar fallback |
| Fabric 1.21.1 | Bubble absent; native fallback |
| NeoForge 1.21.1 (21.1.209) | Bubble absent; exact native fallback |
| NeoForge 26.1.2 | Bubble enabled; native status preserved |
| NeoForge 26.2, 26.3, 26.4.1 | Native 1.0.12 behavior and actual pagination; no Bubble dependency |

The Forge1.20.1 first loopback login attempt disconnected before joining. With only the test observer's resource metadata and disposable local server packet compression fixture corrected, the same exact production JAR passed the Bubble-disabled native fallback test. Both NeoForge 1.0.13 native packet contracts also pass through the new explicit verifyNoticeNode entry with separately prepared accepted local EULA/server fixtures. Ordinary builds remain fixture-independent. No UI Lib styled-runtime compatibility is inferred beyond the prior scoped proof; in particular the earlier Neo1.21.1 optional current Bubble/UI Lib startup timeout remains unverified.

The evidence receipt SHA-256 is 4632c6926a5e06adb3b6d0255dd9e657f4a726c162557fbe904415a160e839d6, archived with 15 genuine 2560×1440 client frames, final/prior/historical JARs, source and loader metadata, full runtime logs and local release-dry-run manifests in the project's private QA evidence directory. All nine existing formal version refs, the source index main and the seven pre-existing local modified/untracked records are preserved. The code candidate is ready for a reviewed PR, read-only CI validation, and an explicitly approved main promotion; no official branch promotion or release occurred.
