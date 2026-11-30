# SmartClean 1.0.9

A new trashed item now resets the countdown of the slot it stacks into.

## New

- **`trash.resetTimerOnStack` (default `true`).** When the same item (same ID and components) is collected again and stacks into an existing trash slot, that slot's retention countdown restarts from the item's full retention time — so the older items in the stack do not expire first while fresh ones keep the slot alive. Set it to `false` to keep the original behaviour, where the slot keeps the expiry time from the moment it was first filled and stacking does not extend it.

## Notes

- Only stacking is affected. A brand-new slot still starts its countdown from the moment the item was inserted, and the per-item retention rules (`retention_per_item.itemKeepDurations`) still decide how long that countdown is. An item configured to never expire stays at "never" as long as its own retention time is 0.
- All eight builds rebuilt at 1.0.9; every other code path is unchanged from 1.0.8.

## Files

| File | Minecraft | Loader | Java |
| --- | --- | --- | --- |
| `smartclean-1.20.1-forge-1.0.9.jar` | 1.20.1 | Forge 47.x | 17 |
| `smartclean-1.19.2-forge-1.0.9.jar` | 1.19.2 | Forge 43.x | 17 |
| `smartclean-1.21.1-neoforge-1.0.9.jar` | 1.21.1 | NeoForge 21.1.x | 21 |
| `smartclean-1.21.1-fabric-1.0.9.jar` | 1.21.1 | Fabric 0.16+ | 21 |
| `smartclean-1.20.1-fabric-1.0.9.jar` | 1.20.1 | Fabric 0.16+ | 17 |
| `smartclean-26.1.2-neoforge-1.0.9.jar` | 26.1.2 | NeoForge 26.1.2.x | 25 |
| `smartclean-26.2-neoforge-1.0.9.jar` | 26.2 | NeoForge 26.2.0.x | 25 |
| `smartclean-26.3-neoforge-1.0.9.jar` | 26.3 | NeoForge 26.3.0.x | 25 |

Fabric builds require Fabric Loader 0.16+ and Fabric API.

---

# SmartClean 1.0.9（中文）

同类物品再堆进回收站已有的格子时，那一格的倒计时会重新开始。

## 新增

- **`trash.resetTimerOnStack`（默认 `true`）**：当同一个物品（同 ID、同组件）再次被回收并堆进已有的回收站槽位时，该槽位的保留倒计时会按该物品的完整保留时长重新计时，避免堆里较早放进来的物品先到期、而新放进去的物品还在的情况。设为 `false` 则保持原来的行为：槽位沿用第一次放入时确定的到期时间，堆叠不延长保留期。

## 说明

- 只影响堆叠。新开的槽位依然从放入那一刻开始计时，具体时长仍由按物品的保留规则（`retention_per_item.itemKeepDurations`）决定。配置为永不过期的物品，在它自己的保留时长为 0 时仍然是「永不」。
- 八套构建统一重建为 1.0.9，其余代码路径与 1.0.8 相同。

## 文件

见上表；Fabric 两套需要 Fabric Loader 0.16+ 与 Fabric API。
