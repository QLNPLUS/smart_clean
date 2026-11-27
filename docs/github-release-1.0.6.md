# SmartClean 1.0.6

Fixes the trash GUI showing stale contents after items were taken out.

## Fix

- **Trash GUI showed items that were already picked up.** `TrashSync` only carried `page`, `pageCount`, `totalItems` and the per-slot countdowns, so the client rendered the slots from its own storage copy. On a client whose copy differed from the server's, taking an item out left the slot still showing it — you would click again and nothing would happen. `TrashSync` now carries the 54 item stacks of the current page, and `TrashPageView` uses that authoritative content (it is dropped on page change and refilled by the next sync).

- Verified on NeoForge 26.3 against a real client: opened the GUI, paged forward and back (`1 / 8` → `3 / 8`), and picked items up — `/data get entity @s Inventory` confirmed the stacks landed in the player inventory.

## Files

| File | Minecraft | Loader | Java |
| --- | --- | --- | --- |
| `smartclean-1.20.1-forge-1.0.6.jar` | 1.20.1 | Forge 47.x | 17 |
| `smartclean-1.19.2-forge-1.0.6.jar` | 1.19.2 | Forge 43.x | 17 |
| `smartclean-1.21.1-neoforge-1.0.6.jar` | 1.21.1 | NeoForge 21.1.x | 21 |
| `smartclean-1.21.1-fabric-1.0.6.jar` | 1.21.1 | Fabric 0.16+ | 21 |
| `smartclean-1.20.1-fabric-1.0.6.jar` | 1.20.1 | Fabric 0.16+ | 17 |
| `smartclean-26.1.2-neoforge-1.0.6.jar` | 26.1.2 | NeoForge 26.1.2.x | 25 |
| `smartclean-26.2-neoforge-1.0.6.jar` | 26.2 | NeoForge 26.2.0.x | 25 |
| `smartclean-26.3-neoforge-1.0.6.jar` | 26.3 | NeoForge 26.3.0.x | 25 |

Fabric builds require Fabric Loader 0.16+ and Fabric API.

---

# SmartClean 1.0.6（中文）

修复从回收站取出物品后界面仍显示原物品的问题。

## 修复

- **取走物品后槽位还显示它。** `TrashSync` 只同步页码、页数、物品总数和各槽倒计时，客户端槽位渲染用的是自己那份回收站存储副本。客户端副本与服务端不一致时，物品取走后槽位仍显示原物品，再点一次却毫无反应。现在 `TrashSync` 携带当前页 54 个物品栈，`TrashPageView` 以服务端下发内容为准（换页时作废，等下一次同步重新填充）。

- 在 NeoForge 26.3 真实客户端上实测：打开界面、前后翻页（`1 / 8` → `3 / 8`）、把物品取进背包，`/data get entity @s Inventory` 确认物品进入玩家背包。

## 文件

见上表；Fabric 两套需要 Fabric Loader 0.16+ 与 Fabric API。
