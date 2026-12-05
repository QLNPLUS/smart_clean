# SmartClean 1.0.11

A new Trash Bag item opens the bin, and clicks it to collect or empty.

## New

- **`smartclean:trash_bag` — the Trash Bag.** Right-click opens the paged trash GUI. Holding it, left-clicking a block collects world drops (and **cancels that one block-breaking action**, so you never mine by accident); crouch + left-click empties the bin and announces it to everyone online. It does not stack.
- **Crafting:** 8 rabbit hide in a ring with 1 string in the centre (a full 3×3 shape).
- **Built-in icon.** The texture is the vanilla bundle sprite shipped inside the mod, so it looks the same on every supported version — including 1.19.2 and 1.20.1, which have no bundle item.

## Config

```toml
[general]
enableTrashBag = true   # default
```

Turning it off means the item is **not registered at all**: it does not exist in the registry, `/give` and `/summon` cannot produce it, and the recipe cannot resolve. (On Forge and NeoForge the registry event runs before the config is loaded, so the switch reads the config file directly at that point.)

## Notes

- All eight builds rebuilt at 1.0.11.
- Verified: the item registers and its display name resolves; the recipe unlocks through `/recipe give`; the GUI path is the same `openMenu` + `sendSync` code as `/smartclean gui`; with the switch off the item turns into `Summoned new Air`.

## Files

| File | Minecraft | Loader | Java |
| --- | --- | --- | --- |
| `smartclean-1.20.1-forge-1.0.11.jar` | 1.20.1 | Forge 47.x | 17 |
| `smartclean-1.19.2-forge-1.0.11.jar` | 1.19.2 | Forge 43.x | 17 |
| `smartclean-1.21.1-neoforge-1.0.11.jar` | 1.21.1 | NeoForge 21.1.x | 21 |
| `smartclean-1.21.1-fabric-1.0.11.jar` | 1.21.1 | Fabric 0.16+ | 21 |
| `smartclean-1.20.1-fabric-1.0.11.jar` | 1.20.1 | Fabric 0.16+ | 17 |
| `smartclean-26.1.2-neoforge-1.0.11.jar` | 26.1.2 | NeoForge 26.1.2.x | 25 |
| `smartclean-26.2-neoforge-1.0.11.jar` | 26.2 | NeoForge 26.2.0.x | 25 |
| `smartclean-26.3-neoforge-1.0.11.jar` | 26.3 | NeoForge 26.3.0.x | 25 |

Fabric builds require Fabric Loader 0.16+ and Fabric API.

---

# SmartClean 1.0.11（中文）

新增收纳袋物品，一手开回收站、一手回收与清空。

## 新增

- **`smartclean:trash_bag`（收纳袋）**：右键打开分页回收站；手持它左键点方块会回收世界掉落物，**并取消这一下挖掘**，不会误把方块挖掉；潜行左键清空回收站并广播给所有人。不可堆叠。
- **合成**：8 个兔子皮围成一圈，中心 1 根线（3×3 全满）。
- **内置图标**：贴图用的是打包在 mod 里的原版收纳袋材质，所以 1.19.2 / 1.20.1 这些还没有收纳袋物品的版本看起来也一致。

## 配置

```toml
[general]
enableTrashBag = true   # 默认开启
```

关闭后物品**完全不注册**：注册表里查不到，`/give`、`/summon` 都拿不出来，合成表也无从匹配。（Forge 与 NeoForge 的注册事件早于配置加载，所以注册阶段是直接读配置文件判断这个开关的。）

## 说明

- 八套构建统一重建为 1.0.11。
- 已验证：物品注册与显示名正常；`/recipe give` 能解锁配方；开界面走的是与 `/smartclean gui` 相同的 `openMenu` + `sendSync`；开关关闭后物品变成 `Summoned new Air`。

## 文件

见上表；Fabric 两套需要 Fabric Loader 0.16+ 与 Fabric API。
