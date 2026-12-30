# SmartClean: NeoForge 1.0.12 three-node Stonecutter experiment

This independently verifies the remaining 1.0.12 lines rather than treating a build-system migration as a 1.0.13 feature port. The formal version branches are still the source of truth while the staged experiments are evaluated.

| Node | Actual Minecraft | NeoForge | ModDevGradle | Native Gradle | Compiler and game JVM | Mod |
| --- | --- | --- | --- | --- | --- | --- |
| 26.2-neoforge | 26.2 | 26.2.0.95 | 2.0.148 | 8.14.2 | 25 | 1.0.12 |
| 26.3-neoforge | 26.3 | 26.3.0.118 | 2.0.148 | 8.14.2 | 25 | 1.0.12 |
| 26.4-neoforge | 26.4.1 | 26.4.1.3-beta | 2.0.148 | 8.14.2 | 25 | 1.0.12 |

The generation layer uses Stonecutter 0.10.2, Gradle 9.8.0 and JDK25. The native Gradle daemon should use JDK21, leaving the pinned Java 25 compilation toolchain intact. Gradle 8.14.2 can fail in Groovy semantic analysis on a fresh build script when its launcher runs on Java 25 (major version 69). This is a build JVM distinction, not a change in the Minecraft runtime or target classfile version.

The common source contains 13 of 17 Java files, representing 1,879 original lines. Eight are identical, and only 12 small conditional blocks span the actual differences: NeoForge 26.3 changes COMMON config to LOCAL and its config file suffix; NeoForge 26.4 changes permission checks, menu opening and slot sections. Native bootstrap, client screen registration, input/rendering and network adapters stay in each pinned target. The three historic products have no BusinessNotice/Bubble transport support; no optional dependency or message behavior is added.

```sh
python -B -m unittest test_build
python -B build.py --matrix
python -B build.py --offline --baseline-dir /independent/verified-1.0.12-jars
python -B build.py 26.4-neoforge --offline --output another-run
```

Generation and native build outputs are disposable and ignored, and are never read from an editable production worktree. The replay guard verifies the selected source against the archived version branch. The comparison checks every non-directory JAR entry, exact class bytes and metadata. Historic resource packaging may differ only in CRLF/LF on JSON files, which is reported explicitly, and historical empty directory headers. No extra filename, resource content or class byte changes are accepted. Exact candidate versus independent untouched control is checked separately, including the compressed ZIP archive excluding only header timestamp fields.

The product version is frozen at 1.0.12. Do not assert Bubble compatibility for these versions or substitute a different loader when verifying them.

## Planned combined nine-node workspace (separate next migration decision)

The existing experiments are deliberately strict **equivalence proofs**, not yet the developer source of truth: their guards intentionally fail when archived behavior changes. Production should not keep nine branch-archives as required build inputs, or ask developers to modify each archive independently.

1. Branch from the current tested experimental chain into a single `feature/stonecutter-workspace`. Record every source tag/ref and the exact original SHA/matrix. Materialize the version-specific resources, native build descriptors and remaining adapters once, using Git's pinned source, not the user's live checkout.
2. Use a root Stonecutter generator with nine MC-version+loader nodes, one version matrix and loader/version capabilities. Use meaningful shared source families (Fabric, Forge, NeoForge) first; only deduplicate across loaders after a verified common contract. Keep later 1.0.12 source or variant explicit until separately requested functionality upgrades. Do not force the 1.0.13 marker or Bubble dependencies into older release lines. Keep per-target loader adapters and version resources under tracked paths alongside the shared tree.
3. Point the actual native Gradle projects' Java source sets at generated source plus their native adapters. Each native wrapper retains the existing Gradle, plugin, official dependency pins, JDK toolchain and metadata. Use Gradle9.8/JDK25 only for Stonecutter generation; use supported native launcher JDKs (Java17 for Gradle7.6, Java17/21 for the existing 8.8 projects; Java21 for Gradle8.14.2 with Java25 target toolchains where needed). Remove the branch-source verification guard from ordinary editable builds once the sources have been safely materialized; keep it as a separate initial baseline gate and source-drift QA fixture.
4. CI builds nine independent jobs, validates target version, loader and required/optional mod dependencies, compares baseline for the initial source migration and tests actual clean counts, native UI pagination and compatible optional notifications. Each target can be built alone after a shared edit; impacted family nodes are tested together before promotion. Version and CF upload workflows remain separate from build verification; no automatic new release merely because the workspace was consolidated.
5. Keep the old formal branches immutable as recoverable release refs, not the on-going development source. Do not rewrite their history or remove application-specific QA. Only after the unified workspace builds every exact release line successfully, receives real native visual checks, has equivalent release workflow dry-runs, and a fresh clone can build without looking up old branches or scratch paths, promote the cohesive feature branch to main using ordinary reviewed merge. Later tested functionality changes should merge to main promptly. Generate releases from pinned commits of the new matrix, keeping each current mod version until explicitly advanced.

This approach reduces the long-term maintenance cost of nine copy-pasted targets and future additions while preserving the older version behavior. It is not a request to merge these pilot-only branch archives into main now, nor a release or functional migration.

The next milestone has one integration branch, one fresh-clone baseline gate and one nine-target runtime/release-workflow gate. Expect the first uncached native NeoForge artifact assembly to take minutes per version, rather than treating the generator's seconds-long run as the cost of the full migration. Reserve roughly 1-2 hours of unattended verification on this machine after integration, with extra time if cold toolchain downloads or game startup failures recur. The code-layout migration itself is a separate reviewable piece of work.


## Verified results and separately isolated dedicated-server fix

All three migrated cold builds and three independent untouched control builds succeed. The candidate and untouched control comprise 57 class entries and 87 non-directory JAR entries in total; all bytes, compressed ZIP payloads and headers other than DOS timestamps match for each pair. The historical frozen products differ only by CRLF/LF in the four JSON language/model/recipe resources, with identical normalized bytes, plus one empty 26.2 directory header. Class files, manifest, mod metadata and every other resource match the historical product. All class major versions remain 69 (Java 25), with no new dependencies or BusinessNotice marker.

| Runtime | Product sample | Dedicated and real client |
| --- | --- | --- |
| 26.2 / 26.2.0.95 | Source-equivalent 1.0.12 | Pass |
| 26.3 / 26.3.0.118 | Source-equivalent 1.0.12 | Pass |
| 26.4.1 / 26.4.1.3-beta | Source-equivalent 1.0.12 and exact frozen historical product | Both fail identically at dedicated startup due to pre-existing unguarded client registry |
| 26.4.1 / 26.4.1.3-beta | Separately fixed 1.0.12, commit 5dc52a8bce47dd7db1556ffd96dd49ccdf7ce99b | Pass (dedicated and real client) |

All three passing actual game sessions verify item storage 0 → 2 → 4, manual cleanup/empty feedback via chat, real three-second countdown and automatic action-bar cleanup. They open the native 90-slot TrashScreen, verify 8 configured pages and 4 visible items on page one, use actual page-button mouse-event handling to switch to the empty next page and back to the 4-item first page, check retained timers, and close the screen. Inputs use the game-version-native left-click button constant (0 on MC26.2, 1 on MC26.3 and MC26.4.1). Each includes three native 2560x1440 screenshots. Bubble is absent throughout; this is the unchanged native 1.0.12 message route.

The 26.4.1 failure is a genuine pre-existing issue: SmartClean initializes SCClient client registry on the physical dedicated server, which has no ClientRegistries class. The separate [dedicated side guard](https://github.com/QLNPLUS/smart_clean/commit/5dc52a8bce47dd7db1556ffd96dd49ccdf7ce99b) is based directly on the original formal version ref, and changes only one source statement to call the same screen-registration method exclusively when FML's actual physical Dist is client. The rebuilt product differs from the equivalence candidate solely by SmartClean.class. It passes the dedicated-start/client-GUI/native-command checks above; no other version, config schema, storage logic, network or UI implementation changes. No modified 1.0.12 artifact is published, and the source-equivalence proof remains intact.

Combined with the prior Fabric, Forge and NeoForge 1.0.13 experiments, all nine formal targets have build-equivalence evidence. There are 20 passing actual unchanged-product sessions, plus one passing isolated 26.4.1 dedicated-side fix session. The earlier optional 1.21.1 Bubble/UI Lib styled-runtime timeout affected both candidate and original reference, and remains explicitly unverified. This record is not a claim that the formal official branches have already converged or that every optional mod/version combination is supported.
