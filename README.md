<div align="center">

<img src="src/main/resources/assets/limitedafk/icon.png" alt="Limited AFK" width="160">

# Limited AFK

**Limit how much of their time players spend AFK, and track everyone's playtime.<br/>All Server-Sided; Players don't need any mods.**

[![Modrinth Downloads](https://img.shields.io/modrinth/dt/WdlqG9Gd?style=for-the-badge&logo=modrinth&logoColor=white&label=Modrinth&color=00AF5C)](https://modrinth.com/mod/limited-afk)
[![CurseForge Downloads](https://img.shields.io/curseforge/dt/1331026?style=for-the-badge&logo=curseforge&logoColor=white&label=CurseForge&color=F16436)](https://www.curseforge.com/minecraft/mc-mods/limited-afk)
[![Minecraft Version](https://img.shields.io/modrinth/game-versions/WdlqG9Gd?style=for-the-badge&label=Minecraft&color=E0A526)](https://modrinth.com/mod/limited-afk/versions)
[![Latest Release](https://img.shields.io/github/v/release/borisshoes/LimitedAFK?style=for-the-badge&label=Release&color=E0A526)](https://github.com/borisshoes/LimitedAFK/releases/latest)

[![Discord](https://img.shields.io/discord/1403978074550439966?style=for-the-badge&logo=discord&logoColor=white&label=Discord&color=5865F2)](https://discord.gg/dTKPeNEg6r)
[![Donate](https://img.shields.io/badge/Support-Donate-EA4AAA?style=for-the-badge)](https://borisshoes.net/donate)
[![Requires Fabric API](https://img.shields.io/badge/Requires-Fabric_API-DBD0B4?style=for-the-badge)](https://modrinth.com/mod/fabric-api)
[![Server-side](https://img.shields.io/badge/Environment-Server--side-C65135?style=for-the-badge)](#installation)

</div>

Limited AFK detects when players are AFK and keeps track of how much of their playtime they spend that way. Players may spend part of their time AFK, but once their AFK time passes a configurable share of their total playtime, they are disconnected while they stay AFK. It only needs to be installed on the server.

## Contents
- [Features](#features)
- [How AFK Detection Works](#how-afk-detection-works)
- [Installation](#installation)
- [Need a Server?](#need-a-server)
- [Commands](#commands)
- [Configuration](#configuration)
- [Permission Nodes](#permission-nodes)
- [Building from Source](#building-from-source)
- [Support and Contributing](#support-and-contributing)
- [Support My Work](#support-my-work)
- [Try My Other Mods!](#try-my-other-mods)
- [License](#license)

## Features
- **A fair AFK limit.** Instead of kicking after a fixed time, players are allowed to spend a set percentage of their total playtime AFK. Players who are usually active earn room for the odd break.
- **Hard to fool.** Activity is judged from several kinds of input together, such as looking around, moving and switching items, so standing in a water stream or holding down a key is not enough.
- **Captchas.** On the strictest detection level, players who seem to be AFK are given a short menu puzzle to prove they are there.
- **Per-player detection levels.** Set a default detection level for the server and a stricter or looser one for individual players.
- **AFK announcements.** Chat is told when a player goes AFK or comes back, and AFK players see a reminder on screen.
- **Playtime tracking.** `/playtime` shows total, active and AFK time for any player, even offline ones, and admins can dump everyone's playtime at once.
- **Built for servers.** No client mods, settings that can be changed without a restart, and a permission node for every command.

## How AFK Detection Works
Limited AFK keeps the time of each player's last action of several kinds: looking around, moving, switching hotbar slots, interacting with blocks or items, mining or dropping items, and chatting. Each kind counts toward whether the player is active if it happened within the last [`afkTimer`](#configuration) seconds. Looking around and moving count the most, so players have to do more than one thing to stay active.

- **LOW** needs the least activity to count as active.
- **MEDIUM** needs a little more, such as also switching items now and then.
- **HIGH** needs the same as MEDIUM, and every [`captchaTimer`](#configuration) seconds it gives a captcha to a player whose activity is low. The captcha is a chest menu where they click the item that looks like, or is named after, the item shown. Solving it marks the player as active. Failing it, closing it or letting it time out marks them as AFK until they are active again.

A player who is AFK has their AFK time added up. When that time reaches [`allowedAfkPercentage`](#configuration) percent of their total playtime, they are disconnected. Players in Creative or Spectator mode are never marked AFK unless `ignoreCreativeAndSpectator` is turned off.

## Installation
1. Install [Fabric Loader](https://fabricmc.net/use/server/) and [Fabric API](https://modrinth.com/mod/fabric-api) on your server.
2. Download Limited AFK from [Modrinth](https://modrinth.com/mod/limited-afk), [CurseForge](https://www.curseforge.com/minecraft/mc-mods/limited-afk) or [GitHub Releases](https://github.com/borisshoes/LimitedAFK/releases) and put the jar in the server's `mods` folder. Every other library the mod uses, including [BorisLib](https://github.com/borisshoes/BorisLib), is bundled in the jar.

Players do not need to install anything.

## Need a Server?
[![RealisticNode Server Hosting](https://raw.githubusercontent.com/borisshoes/ArcanaNovum/main/non-mod-resources/realistic_node.png)](https://realisticnode.com/boris)

I've partnered with **[RealisticNode](https://realisticnode.com/boris)** for Minecraft server hosting. As someone with 15 years of Server Hosting experience, I can say they do everything right: You know exactly what hardware you are paying for, their dashboard is modern and their prices are fair. I put their Ryzen 9 9950X plan through hell with a group of friends and it held up. Use code **`BORIS`** at checkout for **10% off**.

*Disclaimer: I do earn a commission anytime someone uses my link and code, so if you are looking to host a server for you and your friends and you want to support my work, this is one way to do so.*

## Commands
### Player Commands
* `/playtime` Shows how long you have played, and how much of that time you were active or AFK.
* `/afklist` Lists the players online, whether each one is AFK or active, and for how long.

### Admin Commands
* `/playtime <player>` Shows the playtime of another player. Works for offline players. A player named `all` or `actions` must be put in quotes, as in `/playtime "all"`.
* `/playtime all` Shows the playtime of every player who has joined the server. The full list is written to the server console, and a message in chat copies it to your clipboard when clicked.
* `/playtime actions <player>` Shows how long ago an online player last did each kind of action that AFK detection tracks.
* `/afklevel get <player>` Shows a player's AFK detection level.
* `/afklevel set <player> <LOW|MEDIUM|HIGH>` Gives a player their own AFK detection level.
* `/afklevel reset <player>` Puts a player back on the server's default detection level.

## Configuration
Settings are stored in `config/LimitedAFK.properties`. They can also be viewed and changed in game, where changes take effect immediately and are saved.

* `/limitedafk` Lists all settings.
* `/limitedafk <setting> [value]` Shows a setting, or changes it if a value is given.
* `/limitedafk reset <setting>` Resets a setting to its default.
* `/limitedafk resetAll` Resets every setting to its default.

| Setting | Default | Description |
|---|---|---|
| `enabled` | `true` | Whether players are disconnected for spending too much time AFK. AFK detection and playtime tracking keep running when this is off. |
| `allowedAfkPercentage` | `50` | The share of their total playtime, from 0 to 100, that a player can spend AFK before being disconnected. |
| `afkTimer` | `900` | How many seconds an action keeps counting toward a player being active. At least 60. |
| `defaultAfkDetectionLevel` | `LOW` | The detection level for players who do not have their own: `LOW`, `MEDIUM` or `HIGH`. |
| `captchaTimer` | `600` | Seconds between captchas for a player on `HIGH` who seems to be AFK. At least 120. |
| `announceAfk` | `true` | Whether chat is told when a player goes AFK or comes back. |
| `ignoreCreativeAndSpectator` | `true` | Whether players in Creative or Spectator mode are never marked AFK. |
| `logCommandUsage` | `false` | Whether successful command usage is logged to the server console. |

## Permission Nodes
Limited AFK uses Fabric API's permission API for command permissions, so it works with permission mods like LuckPerms. The node names are the same as before Minecraft 26.4, so existing grants keep working. Each node has a fallback vanilla permission level for servers without a permissions mod.

### Player Commands
| Node | Default | Description |
|------|---------|-------------|
| `limitedafk.playtime` | `ALL` | Check your own playtime with `/playtime` |
| `limitedafk.afklist` | `ALL` | See who is AFK with `/afklist` |

### Admin Commands
| Node | Default | Description |
|------|---------|-------------|
| `limitedafk.playtime.others` | `GAMEMASTERS` | Check another player's playtime with `/playtime <player>` |
| `limitedafk.playtime.all` | `GAMEMASTERS` | Show every player's playtime with `/playtime all` |
| `limitedafk.playtime.actions` | `GAMEMASTERS` | Check a player's last actions with `/playtime actions <player>` |
| `limitedafk.afklevel.get` | `GAMEMASTERS` | Read a player's AFK detection level |
| `limitedafk.afklevel.set` | `GAMEMASTERS` | Change a player's AFK detection level |
| `limitedafk.afklevel.reset` | `GAMEMASTERS` | Reset a player's AFK detection level to the default |

### Config Commands
| Node | Default | Description |
|------|---------|-------------|
| `limitedafk.config` | `GAMEMASTERS` | List all config values |
| `limitedafk.config.<name>.get` | `GAMEMASTERS` | Read a specific config value |
| `limitedafk.config.<name>.set` | `GAMEMASTERS` | Change or reset a specific config value |
| `limitedafk.config.reset_all` | `GAMEMASTERS` | Reset every config value to its default |

`<name>` is the setting's name in lower case. For example, the nodes for `afkTimer` are `limitedafk.config.afktimer.get` and `limitedafk.config.afktimer.set`.

## Building from Source
Building requires JDK 25.

```bash
./gradlew build
```

The mod jar is written to `build/libs/`. The build also runs the unit tests.

## Support and Contributing
- Questions and discussion: [Discord](https://discord.gg/dTKPeNEg6r)
- Bug reports and suggestions: [GitHub Issues](https://github.com/borisshoes/LimitedAFK/issues)
- Pull requests are welcome. Each supported Minecraft version has its own branch, so please target the one you are working on.
- Translations are welcome. The language files are in `src/main/resources/assets/limitedafk/lang`.

## Support My Work
Limited AFK and all of my other mods are free and will stay that way. I make them in my spare time, so if they have been useful to you or your server and you would like to help keep development going, you can chip in at [borisshoes.net/donate](https://borisshoes.net/donate). Supporters get access to special skins in [Arcana Novum](https://modrinth.com/mod/arcana-novum), along with a special role and channel on the [Discord](https://discord.gg/dTKPeNEg6r). Every bit is always appreciated.

## Try My Other Mods!
All server-side Fabric mods — no client installation required.

| | Mod | Description | Links |
|:---:|---|---|---|
| <img src="https://cdn.modrinth.com/data/9J7sCd3t/e6ce366187de25be0efc7ecc736fc27f05452888_96.webp" alt="Arcana Novum" width="64"> | **Arcana Novum** | Minecraft's biggest server-side magic mod: powerful items, multiblock structures, custom bosses and deep lore. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/ArcanaNovum) [![Modrinth](https://img.shields.io/badge/Modrinth-00AF5C?logo=modrinth&logoColor=white)](https://modrinth.com/mod/arcana-novum) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/arcana-novum) |
| <img src="https://cdn.modrinth.com/data/xHHbHfVj/c6c224a3d8068cfb9b054e2a03eb9704906dd8cb_96.webp" alt="Ancestral Archetypes" width="64"> | **Ancestral Archetypes** | A highly configurable, Origins-style mod that lets players pick a mob to gain unique abilities! | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/AncestralArchetypes) [![Modrinth](https://img.shields.io/badge/Modrinth-00AF5C?logo=modrinth&logoColor=white)](https://modrinth.com/mod/ancestral-archetypes) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/ancestral-archetypes) |
| <img src="https://cdn.modrinth.com/data/QfXOzeIK/b35cbf33da842f170d0aa562033aaddc2a9ab653_96.webp" alt="Ender Nexus" width="64"> | **Ender Nexus** | Highly configurable /home, /spawn, /warp, /tpa and /rtp commands all in one, and individually disablable. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/EnderNexus/) [![Modrinth](https://img.shields.io/badge/Modrinth-00AF5C?logo=modrinth&logoColor=white)](https://modrinth.com/mod/ender-nexus) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/ender-nexus-fabric-teleports) |
| <img src="https://cdn.modrinth.com/data/Z63eULDV/dae01789d609498b8f1637ab31d8fe20b6108020_96.webp" alt="Fabric Mail" width="64"> | **Fabric Mail** | An in-game virtual mailbox system for sending packages and messages between online and offline players. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/fabric-mail/) [![Modrinth](https://img.shields.io/badge/Modrinth-00AF5C?logo=modrinth&logoColor=white)](https://modrinth.com/mod/fabric-mail) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/fabric-mail) |
| <img src="https://cdn.modrinth.com/data/u40ARaBc/028062616fc2fb729afdbdc697d60f93ff61a918_96.webp" alt="Fabric Trade" width="64"> | **Fabric Trade** | Adds /trade, a secure player-to-player trading interface. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/fabric-trade/) [![Modrinth](https://img.shields.io/badge/Modrinth-00AF5C?logo=modrinth&logoColor=white)](https://modrinth.com/mod/fabric-trade) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/fabric-trade) |
| <img src="https://cdn.modrinth.com/data/klpvLefw/97afbda2e56c3f14e04d0f9e0e1fe99db6bd2f27_96.webp" alt="Links in Chat" width="64"> | **Links in Chat** | Makes URLs posted in chat clickable. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/fabric-linksinchat/) [![Modrinth](https://img.shields.io/badge/Modrinth-00AF5C?logo=modrinth&logoColor=white)](https://modrinth.com/mod/links-in-chat) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/links-in-chat) |
| <img src="https://cdn.modrinth.com/data/C5TrjUEt/dc939ba47afafd637182bff0e566a80173d94c12_96.webp" alt="PulseNet" width="64"> | **PulseNet** | A networking optimization mod that uses packet batching and other optimizations. Fully compatible with Krypton. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/Pulse-MC/PulseNet) [![Modrinth](https://img.shields.io/badge/Modrinth-00AF5C?logo=modrinth&logoColor=white)](https://modrinth.com/mod/pulsenet) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/pulsenet) |

## License
Limited AFK is licensed under the [Open Software License 3.0](LICENSE).

By using this project in any form, you hereby give your "express assent" for the terms of the license of this project, and acknowledge that I, BorisShoes, have fulfilled my obligation under the license to "make a reasonable effort under the circumstances to obtain the express assent of recipients to the terms of this License."
