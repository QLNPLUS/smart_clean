# SmartClean 真实客户端验证手册

这份手册记录用 AgentHelper 驱动 Minecraft 客户端、对回收站 GUI 做端到端验证的完整流程，
以及验证过程中真实踩过的坑。换机器后照着做能直接跑起来。

## 一条命令跑完验证

客户端已启动、已进入世界时：

```bash
python tools/verify_gui.py --port <端口> --name <平台名> [--probe]
```

脚本做的事：

1. 等客户端进入世界（`/status` 的 `inGame`）
2. 打开回收站界面（`/smartclean gui`）
3. 在远处生成一份战利品（`/loot spawn`），立刻把玩家传送走，避免被自己捡回
4. 手动触发一次回收（`/smartclean collect`）
5. 轮询 `/slots` 直到回收站里出现物品
6. 给 `--probe` 平台读页码并点右/左箭头验证翻页
7. 点第一个非空槽（`/slot-click`），再读槽位确认变少
8. 截图留档到 `run/shots/verify-<平台名>.png`

## 平台端口与启动方式

| 平台 | 端口 | 启动 | 进世界方式 |
|---|---|---|---|
| 26.3 NeoForge | 25594 | `./gradlew runClient` | `--quickPlaySingleplayer 'New World 263'` 自动进 |
| 26.2 NeoForge | 25595 | `./gradlew runClient` | 需手动点单人游戏（见下方 early display 阻塞） |
| 26.1.2 NeoForge | — | 未建工程 | — |
| 1.21.1 Fabric | 25590 | `./gradlew runClient` | 停在标题界面，需 `/click` 点进世界 |
| 1.20.1 Fabric | 25592 | `./gradlew runClient` | 停在标题界面，需 `/click` 点进世界 |
| 1.19.2 Forge | 25593 | 先 `./gradlew runServer`，再 `./gradlew runClient` | 客户端配了 `--server 127.0.0.1 --port 25565` 直连 |

监听地址不统一：Fabric / Forge 监听 `127.0.0.1`，NeoForge 26.x 监听 `[::1]`。
脚本两个都试，手动调试时注意别只看 `[::1]`。

## 五个必踩的坑

### 1. 存档必须允许作弊

单人存档 `level.dat` 里的 `Data.allowCommands` 如果是 0，`/give`、`/tp`、`/data get`、`/loot spawn`
全部报 `<--[HERE]`，而 mod 自己的 `/smartclean gui` 照常工作（它不要求 OP），很容易误判成
"命令坏了"。改成 1 即可：

```python
# 见 git 历史里的 level.dat 补丁脚本（gzip + NBT 手写解析）
raw[allowCommands_offset] = 1
```

同时把 `Data.GameType` 设成 1（创造），方便飞行和自由定位。

### 2. 创造模式下按 Q 丢不出物品实体

原版行为：创造模式丢弃物品会直接消失，不生成 `ItemEntity`，回收站永远收不到。
要验证取物必须先 `/gamemode survival` 丢，丢完立刻 `/gamemode creative` 切回来。

更稳的做法是**不用手丢**，直接用战利品表生成：

```text
/loot spawn ~ ~ ~ loot minecraft:chests/simple_dungeon
```

这个命令不受游戏模式影响，生成后立刻 `/tp` 走开（30 格）避免自动拾取。

### 3. 自动回收周期是 5 分钟，不是 60 秒

`config/smartclean-common.toml` 默认 `ticksPerCollect = 6000`（300 秒）。
日志里的"即将在 60s 后回收"只是临近周期的预警。验证等不起，必须手动触发：

```text
/smartclean collect
```

### 4. 回收站里的物品只保留 2 分钟

默认 `ticksKeepAfterCollect = 2400`（120 秒）。到点自动清空，日志会打
`回收站有 N 个槽位到期清空`。所以流程必须是：

**先开界面 → 再回收 → 立刻读槽位**，反过来就会读到空站。

### 5. 旧式 early display 在某些显示会话下起不来

1.21.1-neoforge 和 26.2 启动就崩：

```text
[EARLYDISPLAY/]: Failed to find a primary monitor - this means LWJGL isn't working properly
glfwGetPrimaryMonitor failed.
```

`fmlearlywindow` 在 ModLauncher 主线程初始化 GLFW 时拿不到主显示器。
`jvmArgument '-Dfml.earlyprogresswindow=false'` 已加进 `build.gradle` 也被 gradle 接受，
但 provider 依然初始化。26.3 换成新式 early display，所以同一台机器上它能跑。

结论：这是加载器与本机显示会话的兼容问题，不是 mod 的 bug。
换到有真实显示会话的环境（重启机器 / 非 RDP 的本地会话）再试。

## 各平台验证状态

| 平台 | 界面 | 翻页 | 取物 | 备注 |
|---|---|---|---|---|
| 26.3 NeoForge | ✓ | ✓ `0→1→0` | ✓ 槽位清空 | 完整流程自动化通过 |
| 1.21.1 Fabric | ✓ | — | ✓ 槽位 `2→1`，`carriedAfter` 拿到 egg | 需先点进世界 |
| 1.20.1 Fabric | ✓ | — | ✓ 槽位 `7→6`，`slot_emptied=true` | 需先点进世界 |
| 1.19.2 Forge | ✓ | — | ✓ 槽位 `3→2` | 命令走聊天路径（见下） |
| 1.21.1 NeoForge | ✓（1.0.5 时手动） | ✓ | ✓（含 Shift） | 现在被 early display 阻塞 |
| 26.2 | — | — | — | 同 early display 阻塞 |
| 26.1.2 | — | — | — | 无 run 目录与 agenthelper 工程 |

## 不依赖显示器的验收：服务端 + RCON

客户端因 early display 起不来时，用专用服务器 + RCON 验证服务端逻辑（回收、分页、物品计数、
保留期都在服务端，不经过 GUI）。

`run/server.properties` 打开：

```text
enable-rcon=true
rcon.port=25575
rcon.password=smartclean
server-port=25566
```

RCON 命令序列（注意 RCON 里命令**不带**前导 `/`）：

```text
smartclean status                                    # 基线
forceload add 0 0                                    # 无玩家时区块不加载，不 forceload 回收扫不到物品
loot spawn 8 100 8 loot minecraft:chests/simple_dungeon
smartclean collect
smartclean status                                    # 对比槽数 / 物品数 / 页数 / 保留期
```

三个原被 early display 阻塞的平台就是靠这条链路验完的：

| 平台 | 回收实体 | 回收站 | 页数 | 保留期 |
|---|---|---|---|---|
| 1.21.1-neoforge | 10 | 8/432 槽，28 物品 | 8 | 119s |
| 26.2 | 15 | 9/432 槽，34 物品 | 8 | 120s |
| 26.1.2 | 7 | 6/432 槽，13 物品 | 8 | 120s |

端口分配（多平台同时跑服务端时必须错开）：

| 平台 | server-port | rcon.port |
|---|---|---|
| 26.2 | 25566 | 25575 |
| 26.1.2 | 25567 | 25576 |
| 1.21.1-neoforge | 25568 | 25577 |

两个连带踩出来的坑：

- **run/mods 里的 agenthelper jar 必须匹配目标 MC 版本**：从 26.3 复制到 26.2 时只改了
  `neo_version`，`neoforge.mods.toml` 里还写着 `requires minecraft 26.3`，FML 会在启动时
  直接拒绝（`Mod agenthelper requires minecraft 26.3`）。服务端验收不需要它，移到 `run/_ref/` 即可。
- **端口冲突表现为 `Failed to initialize server`**，崩在 `MinecraftServer.runServer` 第 726 行，
  没有更细的原因，第一次遇到很容易以为是世界或 mod 的问题。

## 1.19.2 的两个额外步骤

1. **服务端世界类型**：`run/server.properties` 的 `level-type` 必须是 `minecraft\:normal`，
   平坦世界会让玩家出生就掉虚空进 `DeathScreen`。改完把旧世界 `mv` 到 `run/_ref/` 备份再重生成。
2. **OP**：专用服务器没有 `allowCommands` 开关，要在 `run/ops.json` 里写玩家条目，
   `online-mode=false` 时用离线 UUID：

   ```python
   import hashlib, uuid
   uuid.UUID(bytes=hashlib.md5(b"OfflinePlayer:Dev").digest(), version=3)
   ```

3. **命令直通**：1.19.2 的 agenthelper 旧版靠反射找 `ClientPacketListener#sendCommand`，
   但该方法在 1.19.2 不存在，`/command` 会返回 409。脚本已内置回退：
   `T` 键开聊天 → `/type` 输入 → 回车。手动调试时同理。

## 标题界面点进世界的坐标（GUI 427×240）

```text
Singleplayer      (213, 118)
世界列表第一条     (213, 60)
Play Selected     (134, 198)
```

26.x 的标题界面布局相同，26.3 因为有 `--quickPlaySingleplayer` 不需要点。

## 断言怎么读

`/slots` 返回的槽位数组里 **`index < 54` 才是回收站槽**，54 之后是玩家背包和快捷栏。
验证"取物成功"要看回收站槽位数量减少，或 `carriedAfter` / `slotNowEmpty`，不要用背包槽位判断。

`--probe` 只在 26.x 的 agenthelper 上可用，返回 `buttonRightX` / `buttonLeftX` / `buttonTop`
和 `menu.getPage()`；1.21.1 / 1.20.1 / 1.19.2 的 agenthelper 没有这个路由。
