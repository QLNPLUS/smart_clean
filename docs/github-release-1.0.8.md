# SmartClean 1.0.8

Taking items out of the trash now shows up immediately instead of up to a second later.

## Fix

- **The trash GUI refreshed on a 20-tick (1 s) periodic sync.** On a real server, taking an item out left the slot looking unchanged for up to a second plus network round-trip. A dirty flag is now set when a trash slot actually gives up an item (`TrashSlot.onTake`), and the server tick pushes the new page content on the next tick — the delay drops from 20 ticks to 1. The 20-tick periodic sync is kept, but now only for countdown values.

- All eight builds rebuilt at 1.0.8; every other code path is unchanged from 1.0.7.

## Files

| File | Minecraft | Loader | Java |
| --- | --- | --- | --- |
| `smartclean-1.20.1-forge-1.0.8.jar` | 1.20.1 | Forge 47.x | 17 |
| `smartclean-1.19.2-forge-1.0.8.jar` | 1.19.2 | Forge 43.x | 17 |
| `smartclean-1.21.1-neoforge-1.0.8.jar` | 1.21.1 | NeoForge 21.1.x | 21 |
| `smartclean-1.21.1-fabric-1.0.8.jar` | 1.21.1 | Fabric 0.16+ | 21 |
| `smartclean-1.20.1-fabric-1.0.8.jar` | 1.20.1 | Fabric 0.16+ | 17 |
| `smartclean-26.1.2-neoforge-1.0.8.jar` | 26.1.2 | NeoForge 26.1.2.x | 25 |
| `smartclean-26.2-neoforge-1.0.8.jar` | 26.2 | NeoForge 26.2.0.x | 25 |
| `smartclean-26.3-neoforge-1.0.8.jar` | 26.3 | NeoForge 26.3.0.x | 25 |

Fabric builds require Fabric Loader 0.16+ and Fabric API.

---

# SmartClean 1.0.8（中文）

从回收站取出物品后界面立刻更新，不再有最多一秒的延迟。

## 修复

- **回收站界面原先靠 20 tick（1 秒）的周期同步刷新。** 真实服务器上取出物品后，槽位最多要一秒加一个网络往返才变化。现在回收站槽位真正交出物品时会置脏标记（`TrashSlot.onTake`），服务端 tick 在下一 tick 就把当前页内容推给客户端，延迟从 20 tick 降到 1。20 tick 的周期同步保留，但只用于倒计时数值。

- 八套构建统一重建为 1.0.8，其余代码路径与 1.0.7 相同。

## 文件

见上表；Fabric 两套需要 Fabric Loader 0.16+ 与 Fabric API。
