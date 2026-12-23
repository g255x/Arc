<p align="left">
  <span>语言：<a href="README.md">English</a> / <a href="README.zh-CN.md">中文</a></span>
</p>
<p align="middle">
  &nbsp;&nbsp;&nbsp;
  <img src="icon/arc_256x256.png" width="64" align="absmiddle" alt="Arc icon" />
  <img src="src/main/resources/assets/arc/textures/logo.png" width="384" align="absmiddle" alt="Arc icon" />
</p>

<p align="center">
  A Fabric utility mod for Minecraft 1.21.1 — combat, movement, rendering and quality-of-life modules,
  with a fully customisable HUD and a bilingual (English / Simplified Chinese) interface.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Minecraft-1.21.1-62b47a?style=flat-square" alt="Minecraft 1.21.1" />
  <img src="https://img.shields.io/badge/Fabric-0.20.1-6c6ce5?style=flat-square" alt="Fabric Loader 0.20.1" />
  <img src="https://img.shields.io/badge/Java-21-orange?style=flat-square" alt="Java 21" />
  <img src="https://img.shields.io/badge/License-GPL--3.0-blue?style=flat-square" alt="License GPL-3.0" />
</p>

> [!WARNING]
> <details>
> <summary>About [https://github.com/HexTech-91/arc-EzOpenSource-4XiQ](https://github.com/HexTech-91/arc-EzOpenSource-4XiQ)</summary>
>
> This is an open-source client that I made. **There are no backdoors.**
>
> - The old version of this client was ported and reworked from a modified Alien base —
>   https://github.com/HexTech-91/arc-EzOpenSource-4XiQ is the old version of this client.
> - It had just been ported, so it was rough around the edges: some base issues were not looked into,
>   and some modules are duplicated.
> - The QQ data and lookup features shown in the UP video were transplanted from Alien-Nightly modules.
>   Those websites cannot even be pinged, so they are harmless.
> - IRC is a local server; no data is sent out.
> - Those porting problems really do exist, and so does the module duplication — it was just made for fun back then.
>
> </details>

## Basic information

| | |
| --- | --- |
| Name | **Arc** |
| Mod ID | `arc` |
| Minecraft | 1.21.1 (Fabric) |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.116.19+1.21.1 |
| Mappings | Yarn 1.21.1+build.3 |
| Java | 21 |
| Version | 1.1.1 |
| Author | G255 |
| License | [GNU GPL v3.0](LICENSE) |
| Credits | Client logic ported from [OpenHachimi](https://github.com/GzSakura1338/OpenHachimi); the older version was based on a modified Alien base |

## Features

- **Combat** — KillAura, AutoCrystal, AutoAnchor, Surround, SelfTrap, AutoTrap, PistonCrystal, MaceSpoof, Criticals,
  SelfAnchorCleaner (anti-anchor), Penetrate (self-block / respawn-anchor insertion), …
- **Movement** — Flight, Speed, ElytraFly, PacketFly, FakeFly, Step, LongJump, Velocity, AntiPhase, VClip, …
- **Render** — ESP, Tracers, HoleESP, Nametags, Shaders, Skybox, custom HUD editor with drag-and-drop elements
- **Players** — AutoArmor, AutoPotion, ChestStealer, InventoryManager, AutoLogin, Replenish, …
- **Client** — English / Simplified Chinese interface (switched independently of the game language), custom title screen,
  custom window icon and a credits page
- **Diagnostics** — a stall watchdog that dumps every thread stack to `logs/arc-stall-*.txt` when the render thread hangs for 3 seconds

## Updates

### 1.1.1

- **Penetrate (anchor insert)** — new `Ready` option: shows `Ready...` on the target while every insert condition except the mining-progress threshold is met; new `ClearDelay` option (ms) controls when the HUD disappears after the target stops being valid (no target / not an anchor / no longer packet-mined); after a successful insert the HUD shows `[n]` (packets sent), and inserted anchors are tagged and protected until consumed.
- **AutoAnchor** — prefers anchors tagged by Penetrate (normal damage / self-damage checks still apply); added a direct anchor-placement path that avoids extra slot switching.
- **AntiAnchor (SelfAnchorCleaner)** — skips tagged insert anchors: no detonation, no obsidian refill.
- **SpeedMine** — new `NoFakeSwitch` option: when progress reaches 100% but the block has not broken yet, really switches to a pickaxe and switches back once the block breaks; new `OnlyAntiCrawl` option applies that only to AntiCrawl mining.
- **AntiCrawl** — hands its current mining target to SpeedMine (used by `OnlyAntiCrawl`).

## Build

Requires **JDK 21**; the Gradle wrapper is included in the repository.

```bash
./gradlew build      # built jar: build/libs/Arc-1.1.1.jar
./gradlew runClient  # start the development client
```

The In-Game Account Switcher (IAS) jar in `lib/` is bundled inside the mod jar for in-game account switching.

## License

Arc is released under the **GNU General Public License v3.0** — you may redistribute and/or modify it,
provided the derivative is also released under GPL-3.0 and keeps the copyright notices and warranty disclaimer.
See [LICENSE](LICENSE) for the full terms.

Third-party components are distributed under their own licenses; the credits page in-game lists them together with their licenses.

## Disclaimer

For learning and research only. Check the rules of any server before using this mod; you are responsible for
anything that results from using it.
