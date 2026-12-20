# SmartClean 1.0.12

Notices can now go to the action bar instead of chat, `/smartclean reload` is a real hot reload, and NeoForge 26.4 is supported.

## New

- **`general.useActionBar`** (default `false`). Turning it on puts pre-collect warnings, "collected" notices, purge notices and Trash Bag feedback into the action bar above the hotbar instead of the chat box. Command output (`/smartclean status`, `help`, …) always stays in chat.
- **NeoForge 26.4 support** (Minecraft 26.4.1). A new `smartclean-26.4.1-neoforge` build joins the lineup — nine builds in total.

## Fixed

- **`/smartclean reload` now really re-reads the config file** on Forge and NeoForge. It used to refresh the config spec but never write the parsed values back, so edits only took effect after a restart. Every documented key is now applied immediately.
- **The page arrows in the trash GUI did nothing on 26.3 and 26.4.** Mouse buttons became 1-based in 26.3, so the "is this a left click" check never matched and clicking the arrows was silently ignored. It now compares against `InputConstants.MOUSE_BUTTON_LEFT`, which is correct on every supported version.
- **Worlds failed to load on 26.4** with `UnsupportedOperationException: Unsupported predicate` — the command permissions were registered as lambdas, which 26.4 rejects. They now use `Commands.hasPermission(...)`.
- The 26.4 startup log no longer claims to be "1.21.1".

## Config

```toml
[general]
useActionBar = false   # default; set true to move notices to the action bar
```

Only warnings, collect/purge notices and Trash Bag feedback are affected. Command replies are unaffected.

## Notes

- All nine builds rebuilt as 1.0.12.
- Verified on 26.4.1 with a real client driven through the GUI: opening the bin, paging 0 → 1 → 2 → 1, shift-collecting an item, and slot timers rendering with correct colours.
- Verified that `useActionBar = true` puts messages in the action bar with zero chat lines, and switching back restores chat delivery — both applied live by `/smartclean reload`, no restart.
- Verified that `ticksPerCollect` and `ticksKeepAfterCollect` edited in the file take effect immediately after `/smartclean reload`.

## Files

See the table above. Fabric builds require Fabric Loader 0.16+ and Fabric API.

---

# SmartClean 1.0.12（中文）

提示可以走 action bar 而不是聊天框，`/smartclean reload` 变成真正的热重载，并新增 NeoForge 26.4 支持。

## 新增

- **`general.useActionBar`**（默认 `false`）：开启后，回收预警、「已回收」、「已清空」以及收纳袋的反馈都会显示在物品栏上方的动作栏，而不是聊天框。命令输出（`/smartclean status`、`help` 等）仍然走聊天框。
- **支持 NeoForge 26.4**（Minecraft 26.4.1）：新增 `smartclean-26.4.1-neoforge` 构建，总数达到九套。

## 修复

- **`/smartclean reload` 在 Forge / NeoForge 上现在真的会重读配置文件**：以前只是刷新了 config spec，解析出来的值没有写回去，改完必须重启才生效。现在所有文档化键值都会立即生效。
- **26.3 与 26.4 上回收界面的翻页按钮点了没反应**：26.3 起鼠标按键编号改成 1-based，判断「是否左键」的条件永远不成立，点箭头被静默忽略。现在改为比较 `InputConstants.MOUSE_BUTTON_LEFT`，各版本都正确。
- **26.4 上世界无法加载**，报 `UnsupportedOperationException: Unsupported predicate` —— 命令权限注册成了 lambda，26.4 不接受。现已改用 `Commands.hasPermission(...)`。
- 26.4 的启动日志不再自称「1.21.1」。

## 配置

```toml
[general]
useActionBar = false   # 默认关闭；改成 true 把提示移到动作栏
```

只影响预警、回收/清空提示与收纳袋反馈，命令回复不受影响。

## 说明

- 九套构建统一重建为 1.0.12。
- 在 26.4.1 上用真实客户端跑过 GUI 验证：打开回收站、翻页 0 → 1 → 2 → 1、shift 取回物品、槽位倒计时文字颜色正常。
- 验证了 `useActionBar = true` 时消息出现在动作栏且聊天框零新增，改回 `false` 恢复走聊天框；两次切换都是 `/smartclean reload` 当场生效，无需重启。
- 验证了配置文件中 `ticksPerCollect`、`ticksKeepAfterCollect` 改动后经 `/smartclean reload` 立即生效。

## 文件

见上表；Fabric 两套需要 Fabric Loader 0.16+ 与 Fabric API。
