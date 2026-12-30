# SmartClean 1.0.13: optional Bubble Anyway notices

SmartClean can mark its short cleanup announcements and player results for compatible Bubble Anyway clients. Installing Bubble Anyway or Sightplane UI Library is optional. SmartClean still uses the original Minecraft system chat/actionbar destination, recipient, configurable template, colors and native fallback. Never route all chat, the operator status report, help output or player messages through this integration.

| Maintained source branch | Includes this integration |
| --- | --- |
| [Forge 1.19.2](https://github.com/QLNPLUS/smart_clean/tree/mc/1.19.2-forge), [Forge 1.20.1](https://github.com/QLNPLUS/smart_clean/tree/mc/1.20.1-forge) | Yes |
| [Fabric 1.20.1](https://github.com/QLNPLUS/smart_clean/tree/mc/1.20.1-fabric), [Fabric 1.21.1](https://github.com/QLNPLUS/smart_clean/tree/mc/1.21.1-fabric) | Yes |
| [NeoForge 1.21.1](https://github.com/QLNPLUS/smart_clean/tree/mc/1.21.1-neoforge), [NeoForge 26.1.2](https://github.com/QLNPLUS/smart_clean/tree/mc/26.1.2-neoforge) | Yes |
| NeoForge 26.2, 26.3, 26.4 | Unchanged; native notifications |

Each supported source branch documents the exact coverage, fallback and native packet verification command in `docs/bubble-notices.md`. SmartClean does not register an extra network payload or demand a client-side mod. Bubble owns rendering and only uses the optional Sightplane skin on versions that support it. This source change does not publish, replace or backfill any CurseForge files.
