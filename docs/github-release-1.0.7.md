# SmartClean 1.0.7

Clears a deprecated mod metadata field on the two 26.x NeoForge builds.

## Fix

- **26.2 and 26.1.2 still declared `logoFile`** in `neoforge.mods.toml`. NeoForge 26.x deprecates it, and 26.3 treats it as an error that leaves the client stuck on the loading-error screen. The fix that went into 26.3 in 1.0.6 was never carried over to these two; both now use `iconFile`.

- The other six builds are unchanged apart from the shared version number.

## Verified on a real client this round

| Platform | GUI opens | Textures | Items taken out |
| --- | --- | --- | --- |
| 26.3 NeoForge | ✓ | ✓ | ✓ slot emptied |
| 26.2 NeoForge | ✓ | ✓ | ✓ carried 1 |
| 26.1.2 NeoForge | ✓ | ✓ | ✓ carried 1 |
| 1.21.1 NeoForge | ✓ | ✓ | ✓ carried 6 eggs |
| 1.21.1 Fabric | ✓ | ✓ | ✓ slots 2 → 1 |
| 1.20.1 Fabric | ✓ | ✓ | ✓ slots 7 → 6 |
| 1.19.2 Forge | ✓ | ✓ | ✓ slots 3 → 2 |

Textures checked by screenshot: chest background, title, page counter, item icons, per-slot countdown numbers, and the greyed-out arrows when only one page exists.

## Files

| File | Minecraft | Loader | Java |
| --- | --- | --- | --- |
| `smartclean-1.20.1-forge-1.0.7.jar` | 1.20.1 | Forge 47.x | 17 |
| `smartclean-1.19.2-forge-1.0.7.jar` | 1.19.2 | Forge 43.x | 17 |
| `smartclean-1.21.1-neoforge-1.0.7.jar` | 1.21.1 | NeoForge 21.1.x | 21 |
| `smartclean-1.21.1-fabric-1.0.7.jar` | 1.21.1 | Fabric 0.16+ | 21 |
| `smartclean-1.20.1-fabric-1.0.7.jar` | 1.20.1 | Fabric 0.16+ | 17 |
| `smartclean-26.1.2-neoforge-1.0.7.jar` | 26.1.2 | NeoForge 26.1.2.x | 25 |
| `smartclean-26.2-neoforge-1.0.7.jar` | 26.2 | NeoForge 26.2.0.x | 25 |
| `smartclean-26.3-neoforge-1.0.7.jar` | 26.3 | NeoForge 26.3.0.x | 25 |

Fabric builds require Fabric Loader 0.16+ and Fabric API.

---

# SmartClean 1.0.7（中文）

清掉两个 26.x NeoForge 构建上的弃用元数据字段。

## 修复

- **26.2 与 26.1.2 的 `neoforge.mods.toml` 还在用 `logoFile`**。NeoForge 26.x 已弃用它，26.3 把它当错误处理会让客户端卡在加载错误界面。1.0.6 里对 26.3 的修复没有同步到这两个版本；现在两版都改用 `iconFile`。

- 其余六个构建除了统一的版本号外没有变化。

## 本轮真实客户端实测

七个平台都能打开回收站界面、贴图正常、并能把物品从槽位取出来：

| 平台 | 开界面 | 贴图 | 取物 |
| --- | --- | --- | --- |
| 26.3 NeoForge | ✓ | ✓ | ✓ 槽位清空 |
| 26.2 NeoForge | ✓ | ✓ | ✓ carried 1 |
| 26.1.2 NeoForge | ✓ | ✓ | ✓ carried 1 |
| 1.21.1 NeoForge | ✓ | ✓ | ✓ carried 6 个鸡蛋 |
| 1.21.1 Fabric | ✓ | ✓ | ✓ 槽位 2 → 1 |
| 1.20.1 Fabric | ✓ | ✓ | ✓ 槽位 7 → 6 |
| 1.19.2 Forge | ✓ | ✓ | ✓ 槽位 3 → 2 |

贴图是逐张截图看的：箱子底图、标题、页码、物品图标、每格左上角倒计时、只有一页时两侧箭头的灰色禁用态。

## 文件

见上表；Fabric 两套需要 Fabric Loader 0.16+ 与 Fabric API。
