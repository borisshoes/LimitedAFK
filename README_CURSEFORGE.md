![Limited AFK](https://media.forgecdn.net/avatars/thumbnails/1408/458/256/256/638912727134752343.png)

# Limited AFK

**Limit how much of their time players spend AFK, and track everyone's playtime. All Server-Sided; Players don't need any mods.**

[![Minecraft Version](https://cf.way2muchnoise.eu/versions/Minecraft_1331026_latest.svg?badge_style=for_the_badge)](https://www.curseforge.com/minecraft/mc-mods/limited-afk/files) [![Server-side](https://img.shields.io/badge/Environment-Server--side-C65135?style=for-the-badge)](https://www.curseforge.com/minecraft/mc-mods/limited-afk/files) [![Requires Fabric API](https://img.shields.io/badge/Requires-Fabric_API-DBD0B4?style=for-the-badge)](https://www.curseforge.com/minecraft/mc-mods/fabric-api)

[![Discord](https://img.shields.io/discord/1403978074550439966?style=for-the-badge&logo=discord&logoColor=white&label=Discord&color=5865F2)](https://discord.gg/dTKPeNEg6r) [![Source](https://img.shields.io/badge/Source-GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/borisshoes/LimitedAFK) [![Donate](https://img.shields.io/badge/Support-Donate-EA4AAA?style=for-the-badge)](https://borisshoes.net/donate)

## Features

- **A fair AFK limit.** Instead of kicking after a fixed time, players are allowed to spend a set percentage of their total playtime AFK. Players who are usually active earn room for the odd break.
- **Hard to fool.** Activity is judged from several kinds of input together, such as looking around, moving and switching items, so standing in a water stream or holding down a key is not enough.
- **Captchas.** On the strictest detection level, players who seem to be AFK are given a short menu puzzle to prove they are there.
- **Per-player detection levels.** Set a default detection level for the server and a stricter or looser one for individual players.
- **AFK announcements.** Chat is told when a player goes AFK or comes back, and AFK players see a reminder on screen.
- **Playtime tracking.** `/playtime` shows total, active and AFK time for any player, even offline ones, and admins can dump everyone's playtime at once.
- **Built for servers.** No client mods, settings that can be changed without a restart, and a permission node for every command.

## How It Works

A player counts as active while they have recently done several kinds of things, such as looking around, moving and switching items. Once they stop, they are marked AFK and their AFK time starts adding up. When that time reaches `allowedAfkPercentage` percent (50% by default) of their total playtime, they are disconnected. Three detection levels, LOW, MEDIUM and HIGH, set how much activity is needed, and HIGH also gives players with low activity a captcha to solve.

## Server Setup

Install Fabric Loader and [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) on your server, then put the Limited AFK jar in the `mods` folder. Every other library is bundled, and players do not need to install anything. The settings are in `config/LimitedAFK.properties` or in game with `/limitedafk`.

## Need a Server?

[![RealisticNode Server Hosting](https://raw.githubusercontent.com/borisshoes/ArcanaNovum/main/non-mod-resources/realistic_node_837x80.png)](https://realisticnode.com/boris)

I've partnered with **[RealisticNode](https://realisticnode.com/boris)** for Minecraft server hosting. As someone with 15 years of Server Hosting experience, I can say they do everything right: You know exactly what hardware you are paying for, their dashboard is modern and their prices are fair. I put their Ryzen 9 9950X plan through hell with a group of friends and it held up. Use code **`BORIS`** at checkout for **10% off**.

*Disclaimer: I do earn a commission anytime someone uses my link and code, so if you are looking to host a server for you and your friends and you want to support my work, this is one way to do so.*

## Commands

* `/playtime` Shows how long you have played, and how much of that time you were active or AFK.
* `/afklist` Lists the players online and whether each one is AFK.

Admins can check any player's playtime and last actions, dump every player's playtime at once, and give individual players their own detection level with `/afklevel`. Every setting can be viewed and changed in game with `/limitedafk`, and every command has a Fabric API permission node with a vanilla permission level fallback.

The full reference is on GitHub: [how detection works](https://github.com/borisshoes/LimitedAFK#how-afk-detection-works), [commands](https://github.com/borisshoes/LimitedAFK#commands), [configuration](https://github.com/borisshoes/LimitedAFK#configuration) and [permission nodes](https://github.com/borisshoes/LimitedAFK#permission-nodes).

## Try My Other Mods!

All server-side Fabric mods — no client installation required.

| | Mod | Description | Links |
|:---:|---|---|---|
| ![Arcana Novum](https://media.forgecdn.net/avatars/thumbnails/1408/440/64/64/638912711745820513.png) | **Arcana Novum** | Minecraft's biggest server-side magic mod: powerful items, multiblock structures, custom bosses and deep lore. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/ArcanaNovum) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/arcana-novum) |
| ![Ancestral Archetypes](https://media.forgecdn.net/avatars/thumbnails/1408/450/64/64/638912717043980891.png) | **Ancestral Archetypes** | A highly configurable, Origins-style mod that lets players pick a mob to gain unique abilities! | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/AncestralArchetypes) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/ancestral-archetypes) |
| ![Ender Nexus](https://media.forgecdn.net/avatars/thumbnails/1408/451/64/64/638912720263764058.png) | **Ender Nexus** | Highly configurable /home, /spawn, /warp, /tpa and /rtp commands all in one, and individually disablable. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/EnderNexus/) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/ender-nexus-fabric-teleports) |
| ![Fabric Mail](https://media.forgecdn.net/avatars/thumbnails/1408/452/64/64/638912722073531988.png) | **Fabric Mail** | An in-game virtual mailbox system for sending packages and messages between online and offline players. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/fabric-mail/) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/fabric-mail) |
| ![Fabric Trade](https://media.forgecdn.net/avatars/thumbnails/1408/454/64/64/638912725376402999.png) | **Fabric Trade** | Adds /trade, a secure player-to-player trading interface. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/fabric-trade/) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/fabric-trade) |
| ![Links in Chat](https://media.forgecdn.net/avatars/thumbnails/1408/459/64/64/638912728833894506.png) | **Links in Chat** | Makes URLs posted in chat clickable. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/borisshoes/fabric-linksinchat/) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/links-in-chat) |
| ![PulseNet](https://media.forgecdn.net/avatars/thumbnails/1869/980/64/64/639172576844358822.png) | **PulseNet** | A networking optimization mod that uses packet batching and other optimizations. Fully compatible with Krypton. | [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/Pulse-MC/PulseNet) [![CurseForge](https://img.shields.io/badge/CurseForge-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/pulsenet) |

## Support

Questions go to the [Discord](https://discord.gg/dTKPeNEg6r), and bug reports and suggestions go to [GitHub Issues](https://github.com/borisshoes/LimitedAFK/issues).

## Support My Work

Limited AFK and all of my other mods are free and will stay that way. I make them in my spare time, so if they have been useful to you or your server and you would like to help keep development going, you can chip in at [borisshoes.net/donate](https://borisshoes.net/donate). Supporters get access to special skins in [Arcana Novum](https://www.curseforge.com/minecraft/mc-mods/arcana-novum), along with a special role and channel on the [Discord](https://discord.gg/dTKPeNEg6r). Every bit is always appreciated.

### License Notice

By using this project in any form, you hereby give your "express assent" for the terms of the license of this project, and acknowledge that I, BorisShoes, have fulfilled my obligation under the license to "make a reasonable effort under the circumstances to obtain the express assent of recipients to the terms of this License."
