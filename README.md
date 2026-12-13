# Arc

Minecraft **1.21.1** Fabric 客户端模组，基于 [OpenHachimi](https://github.com/Hachimi-me) 的客户端逻辑移植并做了本地化与功能扩展。

- 模组 ID：`arc`
- 版本：1.0.0
- 作者：G255
- 许可证：**GNU General Public License v3.0**（见 [LICENSE](LICENSE)）

## 构建

需要 JDK 21 与 Gradle Wrapper（仓库内含）。

```bash
./gradlew build          # 产物在 build/libs/Arc-<version>.jar
./gradlew runClient      # 启动开发客户端
```

`lib/` 下的 In-Game Account Switcher（IAS）会随 jar 内嵌打包，用于游戏内切换账号。

## 功能概览

- **战斗**：KillAura / AutoCrystal / AutoAnchor / Surround / SelfTrap / MaceSpoof 等
- **移动**：Flight / Speed / ElytraFly / Step / LongJump 等
- **渲染**：ESP / Tracers / HoleESP / Nametags / Shaders / 自定义 HUD 编辑器
- **玩家**：AutoArmor / AutoPotion / ChestStealer / InventoryTweaks 等
- **客户端**：完整中文界面（与游戏语言解耦，可在设置里切换中/英）、HUD 元素可自由拖拽

新增内容相对上游：

- 中英双语系统（`TextManager` + `assets/arc/lang/*.json`，含枚举选项翻译）
- 自定义主界面、窗口图标、鸣谢页
- `SelfAnchorCleaner`（反锚包围：扫锚 → 补萤石/引爆 → 回填黑曜石）
- `Penetrate` 的「塞脚 → 重生锚」双模式：**原版**（单次放置）/ **灌包**（同 tick 连发放置包）
- 卡死自证看门狗：渲染线程卡住 3 秒会把全部线程栈写到 `logs/arc-stall-*.txt`

## 许可证

本项目以 **GPL-3.0** 发布：你可以再分发和/或修改本程序，但必须同样以 GPL-3.0 开源，
并保留版权声明与免责条款。完整条款见仓库根目录 [LICENSE](LICENSE)。

第三方组件按其自身许可证分发，鸣谢名单与各自许可证可在游戏内「鸣谢」页查看。

## 免责声明

仅供学习与研究使用。在多人服务器使用前请自行确认该服务器规则；因使用本模组产生的任何后果由使用者自行承担。
