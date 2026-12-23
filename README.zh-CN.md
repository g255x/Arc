<p align="left">
  <span>语言：<a href="README.md">English</a> / <a href="README.zh-CN.md">中文</a></span>
</p>
<p align="middle">
  &nbsp;&nbsp;&nbsp;
  <img src="icon/arc_256x256.png" width="64" align="absmiddle" alt="Arc 图标" />
  <img src="src/main/resources/assets/arc/textures/logo.png" width="384" align="absmiddle" alt="Arc 图标" />
</p>

<p align="center">
  Minecraft 1.21.1 的 Fabric 辅助模组 —— 战斗、移动、渲染与实用功能模块，
  带有可完全自定义的 HUD 和英 / 简中双语界面。
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Minecraft-1.21.1-62b47a?style=flat-square" alt="Minecraft 1.21.1" />
  <img src="https://img.shields.io/badge/Fabric-0.20.1-6c6ce5?style=flat-square" alt="Fabric Loader 0.20.1" />
  <img src="https://img.shields.io/badge/Java-21-orange?style=flat-square" alt="Java 21" />
  <img src="https://img.shields.io/badge/License-GPL--3.0-blue?style=flat-square" alt="License GPL-3.0" />
</p>

> [!WARNING]
> <details>
> <summary>关于 [https://github.com/HexTech-91/arc-EzOpenSource-4XiQ](https://github.com/HexTech-91/arc-EzOpenSource-4XiQ)</summary>
>
> 这是我做的开源客户端，**没有后门。**
>
> - 本客户端的老版本是从 Alien 魔改 base 移植二改而来 ——
>   https://github.com/HexTech-91/arc-EzOpenSource-4XiQ 就是老版本客户端。
> - 刚移植的时候很粗糙：base 的一些问题没有注意，也确实有模块的重复。
> - UP 视频里那些关于 QQ 数据以及查询的内容，都是从 Alien-Nightly 的模块移植过来的；
>   那些网站也 ping 不通，没有什么危害。
> - IRC 是本地服务器，没有数据外传。
> - 客户端的这些移植问题确实存在，也确实有模块的重复 —— 当时也是做着玩的。
>
> </details>

## 基本信息

| | |
| --- | --- |
| 名称 | **Arc** |
| 模组 ID | `arc` |
| Minecraft | 1.21.1（Fabric） |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.116.19+1.21.1 |
| 映射 | Yarn 1.21.1+build.3 |
| Java | 21 |
| 版本 | 1.1.1 |
| 作者 | G255 |
| 许可证 | [GNU GPL v3.0](LICENSE) |
| 致谢 | 客户端逻辑移植自 [OpenHachimi](https://github.com/GzSakura1338/OpenHachimi)；更早的版本基于 Alien 魔改 base |

## 功能特性

- **战斗** — KillAura、AutoCrystal、AutoAnchor、Surround、SelfTrap、AutoTrap、PistonCrystal、MaceSpoof、Criticals、
  SelfAnchorCleaner（反锚）、Penetrate（自围 / 重生锚塞入）……
- **移动** — Flight、Speed、ElytraFly、PacketFly、FakeFly、Step、LongJump、Velocity、AntiPhase、VClip……
- **渲染** — ESP、Tracers、HoleESP、Nametags、Shaders、Skybox，可拖拽元素的 HUD 编辑器
- **玩家** — AutoArmor、AutoPotion、ChestStealer、InventoryManager、AutoLogin、Replenish……
- **客户端** — 英文 / 简体中文界面（与游戏语言解耦、可单独切换）、自定义主界面、
  自定义窗口图标和鸣谢页
- **诊断** — 卡死看门狗：渲染线程卡住 3 秒会把全部线程栈写到 `logs/arc-stall-*.txt`

## 更新内容

### 1.1.1

- **Penetrate（塞锚）** — 新增 `Ready`：除包挖进度外满足全部塞入条件、但进度未到 InsertPercent 时，HUD 在目标格显示 `Ready...`；新增 `ClearDelay`（毫秒）：目标失效（没目标 / 不是锚 / 没在包挖这一格）后 HUD 延迟消失；塞入成功后 HUD 显示 `[n]`（发包数），塞入的锚会打标签保护直到被消耗。
- **AutoAnchor** — 优先使用 Penetrate 打过标签的锚位（仍按正常伤害 / 自伤规则筛选）；新增直接放锚路径，避免多余换槽。
- **AntiAnchor（SelfAnchorCleaner / 反锚包围）** — 跳过塞锚打过标签的锚位：不引爆、不回填黑曜石。
- **SpeedMine（包挖）** — 新增 `NoFakeSwitch`（防假切）：进度 100% 但方块还没破时真实切到镐子、破块后切回；新增 `OnlyAntiCrawl`（仅反趴下）：只对反趴下模块的包挖启用防假切。
- **AntiCrawl（反趴下）** — 把当前挖掘目标交给包挖（供 `OnlyAntiCrawl` 使用）。

## 构建

需要 **JDK 21**；仓库内已包含 Gradle Wrapper。

```bash
./gradlew build      # 产物：build/libs/Arc-1.1.1.jar
./gradlew runClient  # 启动开发客户端
```

`lib/` 下的 In-Game Account Switcher（IAS）会内嵌打包进模组 jar，用于游戏内切换账号。

## 许可证

Arc 以 **GNU General Public License v3.0** 发布 —— 你可以再分发和 / 或修改本程序，
但衍生作品同样需要以 GPL-3.0 开源，并保留版权声明与免责条款。完整条款见 [LICENSE](LICENSE)。

第三方组件按各自的许可证分发；游戏内鸣谢页列出了它们及对应的许可证。

## 免责声明

仅供学习与研究使用。在多人服务器使用前请自行确认服务器规则；因使用本模组产生的任何后果由使用者自行承担。
