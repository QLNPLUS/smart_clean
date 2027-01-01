# SmartClean

基于 [ClearDrops](https://github.com/YuWan-030/cleardrops) 的掉落物回收与自动清理模组。支持分页回收站、按物品独立保留时间、压缩规则和原生聊天 / action bar 提示。

> 当前分支是统一 Stonecutter 工作区候选，尚未取代正式版本分支，也不会发布 CurseForge 文件。所有历史版本提交仍然可恢复。

## 版本与加载器

以 `targets.json` 为唯一构建矩阵。Minecraft 版本与模组版本是两个不同的字段，保留七个既有 1.0.13 和两个既有 1.0.12 版本，不隐式升级功能。

| Minecraft | Loader pin | Mod | Java toolchain | Native Gradle |
| --- | --- | --- | --- | --- |
| 1.19.2 | Forge 43.4.0 | 1.0.13 | 17 | 7.6 |
| 1.20.1 | Fabric 0.16.14 | 1.0.13 | 17 | 8.8 |
| 1.20.1 | Forge 47.3.0 | 1.0.13 | 17 | 8.8 |
| 1.21.1 | Fabric 0.16.14 | 1.0.13 | 21 | 8.8 |
| 1.21.1 | NeoForge 21.1.209 | 1.0.13 | 21 | 8.14.2 |
| 26.1.2 | NeoForge 26.1.2.114 | 1.0.13 | 25 | 8.14.2 |
| 26.2 | NeoForge 26.2.0.95 | 1.0.12 | 25 | 8.14.2 |
| 26.3 | NeoForge 26.3.0.118 | 1.0.12 | 25 | 8.14.2 |
| 26.4.1 | NeoForge 26.4.1.3-beta | 1.0.13 | 25 | 8.14.2 |

1.0.13 保留原生提示及既有 Bubble Anyway 通知协议标记（不是强制依赖）；1.0.12 保留原生消息与既有功能。例外：26.4.1 的 1.0.13 只含专用服务器启动修复（`dedicatedSideFixRef`），保持原生通知，不带 Bubble 协议标记。不要把未验证的跨版本 Bubble / UI Lib 组合当作兼容目标。

## 工作区

- `families/{fabric-1.0.13,forge-1.0.13,neo-1.0.13,neo-1.0.12}/src/main/java`：编辑各组共享 Java 源码，有限的实际 API 变化用 Stonecutter 条件分支处理。
- `platforms/<node>/src/main/java`：仅该加载器 / 版本的真实适配代码。
- `platforms/<node>/src/main/resources`：原生资源、模组信息、依赖范围及各版本专属内容。
- `platforms/<node>`：保留原本的 Gradle wrapper、构建插件、工具链与通知契约测试。
- `build/generated/stonecutter/<node>`：根构建自动生成的共享源码，不编辑、不提交。
- `targets.json`：版本、加载器、原始来源提交、构建产物和工具链的单一机读矩阵。

根工程通过 Gradle 9.8.0 / JDK25 / Stonecutter0.10.2 调度四个源码组，再调用对应原生 Gradle wrapper。旧 Gradle 的运行 JVM 与 MC 编译 / 游戏 JVM 分开，尤其 Gradle8.14.2 使用 JDK21 daemon，而 26.x 编译和游戏保持 JDK25。

### 构建

安装 JDK17、21、25。设置 `JAVA17_HOME`、`JAVA21_HOME`、`JAVA25_HOME`；根 Gradle 的 `JAVA_HOME` 使用 JDK25。根命令会自动配置原生 Gradle 的启动 JVM 和编译工具链路径，不需要本机绝对路径写入项目。

Windows PowerShell:

```powershell
$env:JAVA_HOME = $env:JAVA25_HOME
.\gradlew.bat targetMatrix
.\gradlew.bat buildNode '-Pnode=1.21.1-neoforge'
.\gradlew.bat buildFamily '-Pfamily=neo-1.0.12'
.\gradlew.bat buildMatrix
.\gradlew.bat releaseDryRun '-Pnode=1.21.1-neoforge'
```

Linux/macOS:

```sh
export JAVA_HOME="$JAVA25_HOME"
./gradlew buildNode -Pnode=1.21.1-neoforge
./gradlew buildMatrix
./gradlew releaseDryRun -Pnode=1.21.1-neoforge
```

已有缓存时可以使用 `--offline`。产物在 `platforms/<node>/build/libs`。只想打开某个原生开发工程时先运行根工程 `generateNode -Pnode=<node>`，再在相应平台目录使用其原生 wrapper / IDE 运行任务。不要手动改生成的文件。共享代码改动后重新生成并构建受影响的整个 family。

1.0.13 的 Fabric / Forge 根构建额外执行无需服务器夹具的原有 `noticeContract` 测试。NeoForge 的相同契约需要真实隔离服务器及用户已接受的 EULA，因此通过根命令 `verifyNoticeNode -Pnode=<node>` 显式运行，普通构建及 CI 不创建或接受 EULA，也不依赖测试世界。CI 读取同一份 targets.json 组成九目标矩阵，只构建、验证、生成本地 release dry-run 清单与短期 Actions 构建工件；无 CurseForge 上传、无 tag 创建、无 GitHub Release。真正发布仍需独立确认。

## 历史与验证

原本 `mc/*` 分支的源码、提交和历史发布记录继续保留；它们不再作为候选工作区日常构建的依赖。新的代码变更在统一工作区开发，旧版本发布记录从原 commit 可恢复。正式切换待完整验证和确认后进行。

- [统一迁移方案、版本对应与回滚](docs/stonecutter-workspace.md)
- [既有可选气泡提示说明](docs/optional-bubble-notices.md)
- [既有测试说明](docs/TESTING.md)
- [许可证](LICENSE)
