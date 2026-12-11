# QFoldMod

A client-side Fabric mod for Hypixel SkyBlock.

Open the settings with `/qf` (or `/qfold`). Each category can be turned off entirely from the **Master** tab.

## Requirements

- Minecraft 26.2, Fabric Loader 0.19.3+, Java 25
- [Fabric API](https://modrinth.com/mod/fabric-api)
- [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin)
- [Hypixel Mod API](https://modrinth.com/mod/hypixel-mod-api)

## Features

### General
- **Mute Duplex Arrow**: Mutes the extra arrow sound from Duplex
- **Sword Blocking**: Brings back sword blocking

### Diana
- **Trackers**: Profit and Mob trackers for Diana
- **Party Commands**: Various Diana commands for mobs, loot, etc.
- **Burrow Speed**: Compares your last burrow dig time to your average
- **Rare Mob Kill Time**: Shows how long rare mobs took to kill, with personal bests. Runic personal bests are stored separately

### Dungeons
- **Crystal Spawn Timer**: Counts down to the next set of crystals in Maxor
- **Last Breath Timer**: Shows when you released Last Breath in Storm
- **RTCA Display**: Shows the XP or runs needed to reach class average 50 while in the Dungeoneering skill menu
- **Terminal Title Filter**: Hides other players' terminal titles in Phase 3
- **Simon Says Time**: Shows your Simon Says completion time in chat
- **I4 Time**: Shows your I4 completion time in chat
- **I4 Incomplete Warning**: Sends a warning if I4 isn't done when the last section starts
- **Explosive Shot**: Calculates Explosive Shot damage per mob
- **Show Extra Stats**: Automatically runs `/showextrastats` after a run

### Foraging
- **Hide Floating Tree Blocks**: Hides the floating blocks that appear while cutting trees
- **Contests**: Reminders, pace, and log estimates for Miria's and Agatha's contests
- **Render**: Monochrome terrain and hidden clutter on the foraging islands so trees stand out
- **Mute Foraging Sounds**: Mutes selected noisy sounds on the foraging islands
- **Tree Gifts**: Condenses tree gift messages and adds sound options

### Safari
- **Cooldown Notifier**: Notifies you when your Safari warp cooldown is over
- **Ping on Safari enter**: Plays a sound when someone enters the Safari

### Misc
- **Resource Pack**: Tweaks for the SkyBlock resource pack, such as blocking or remapping item textures

## Network usage

QFoldMod connects to the following services:

- **Coflnet** (`sky.coflnet.com`): lowest BIN prices for the Diana profit tracker.
- **Hypixel API** (`api.hypixel.net`): Bazaar prices for the Diana profit tracker.
- **Mojang** (`sessionserver.mojang.com`): looking up party members' usernames from their UUIDs.
- **Hypixel's resource pack URL**: downloading the SkyBlock resource pack when the Resource Pack feature's local download is enabled.

No personal data is collected or sent anywhere else.

## License

[MIT](LICENSE)
