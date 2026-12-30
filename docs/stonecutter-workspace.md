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
