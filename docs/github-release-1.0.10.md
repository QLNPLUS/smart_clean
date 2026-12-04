# SmartClean 1.0.10

Countdown text can now be shown as `mm:ss`, and a 26.x text-colour bug that hid the GUI labels is fixed.

## New

- **`trash.timerFormat`** — `compact` (default, `119s` / `2m` / `1h`) or `mm:ss` (`02:34`). With `mm:ss`, one hour and above still shows as `1h`, because six characters cannot fit in an 18-pixel slot.
- **`trash.timerScale`** — font-size multiplier for the countdown, `0.5`–`1.5`, default `1.0`. The `mm:ss` format additionally scales to `0.6` on its own, since five characters at the normal font are about 26 GUI pixels wide and would spill into the neighbouring slot. Measured at 0.6: the text is 32 screen pixels wide inside a 36-pixel slot.

Both only matter when `trash.showSlotTimers` is on.

## Fixed

- **On NeoForge 26.x the title, page indicator and item count were invisible.** `GuiGraphicsExtractor.text` silently skips a call when `ARGB.alpha(color) == 0`, and those labels passed `0x404040` / `0x606060` with no alpha bits. They are now `0xFF404040` / `0xFF606060`. Affects 26.1.2, 26.2 and 26.3.

## Notes

- All eight builds rebuilt at 1.0.10; the trash/stacking logic is unchanged from 1.0.9.
- Verified on a real client (NeoForge 26.3): the countdown renders five characters including the colon, 32 px wide and 8 px tall inside a 18 px slot, with the neighbouring slot untouched.

## Files

| File | Minecraft | Loader | Java |
| --- | --- | --- | --- |
| `smartclean-1.20.1-forge-1.0.10.jar` | 1.20.1 | Forge 47.x | 17 |
| `smartclean-1.19.2-forge-1.0.10.jar` | 1.19.2 | Forge 43.x | 17 |
| `smartclean-1.21.1-neoforge-1.0.10.jar` | 1.21.1 | NeoForge 21.1.x | 21 |
| `smartclean-1.21.1-fabric-1.0.10.jar` | 1.21.1 | Fabric 0.16+ | 21 |
| `smartclean-1.20.1-fabric-1.0.10.jar` | 1.20.1 | Fabric 0.16+ | 17 |
| `smartclean-26.1.2-neoforge-1.0.10.jar` | 26.1.2 | NeoForge 26.1.2.x | 25 |
| `smartclean-26.2-neoforge-1.0.10.jar` | 26.2 | NeoForge 26.2.0.x | 25 |
| `smartclean-26.3-neoforge-1.0.10.jar` | 26.3 | NeoForge 26.3.0.x | 25 |

Fabric builds require Fabric Loader 0.16+ and Fabric API.

---

# SmartClean 1.0.10（中文）

倒计时可以显示成 `mm:ss`，并修掉了 26.x 上界面文字颜色导致标题看不见的问题。

## 新增

- **`trash.timerFormat`**：`compact`（默认，`119s` / `2m` / `1h`）或 `mm:ss`（`02:34`）。用 `mm:ss` 时，一小时以上仍显示为 `1h`，因为六个字符塞不进 18 像素的槽位。
- **`trash.timerScale`**：倒计时字号倍率，`0.5`–`1.5`，默认 `1.0`。`mm:ss` 会在该值上再自动乘 `0.6`——五个字符按原字号约 26 个 GUI 像素宽，会压到相邻格子；实测 0.6 时文字宽 32 屏幕像素，落在 36 像素的槽位内。

两项都只在 `trash.showSlotTimers` 打开时才起作用。

## 修复

- **NeoForge 26.x 上标题、页码和物品数量完全不显示。** 26.x 的 `GuiGraphicsExtractor.text` 在 `ARGB.alpha(color) == 0` 时直接跳过绘制，而这几个标签传的是没有 alpha 位的 `0x404040` / `0x606060`。现改为 `0xFF404040` / `0xFF606060`，涉及 26.1.2、26.2、26.3。

## 说明

- 八套构建统一重建为 1.0.10，回收/堆叠逻辑与 1.0.9 相同。
- 已在真实客户端（NeoForge 26.3）验证：倒计时显示五个字符（含冒号），在 18 像素槽位内宽 32 像素、高 8 像素，相邻槽位不受影响。

## 文件

见上表；Fabric 两套需要 Fabric Loader 0.16+ 与 Fabric API。
