# Game Rules – WorldPainter Plugin Documentation

Game Rules is a WorldPainter plugin that sets Minecraft's game rules for a world before you launch it. You choose the rules in WorldPainter, and they are already in place when you first open the exported map.

## Overview

| Item | Value |
|---|---|
| Plugin name | Game Rules (`org.gamerules`), version 1.0.0 |
| WorldPainter | 2.27.1 (the version the plugin is built against) |
| Java | 17 |
| Minecraft | 1.15.2 and later, chosen in the plugin's window |

## Interface

![The Game Rules window in WorldPainter](images/game-rules-window.png)

| Control | What it does |
|---|---|
| Minecraft version | The version you will play the map in. The list only shows rules that version has. A warning appears if it doesn't match the world's map format. |
| Find a rule | Filters the list by name or description. |
| Rule list | A tick box or number for each rule, with Minecraft's own name for it on the right. Rules you have changed are shown in bold. Hover over a rule to see what it does and its default. |
| Set the rules again every time the map is opened | Off: the rules are set the first time the map is opened, so you can change them in game afterwards. On: they are put back every time. |
| Reset to Minecraft defaults | Puts every rule back to its default. |

## Installing

You must use Dude's plugin loader to use this plugin.

## Quick start

1. Open your world in WorldPainter and click the **Game Rules** button at the bottom of the Tools panel.

2. Choose the Minecraft version you will play the map in.

3. Change the rules you want and press OK.

4. Save the world and export it as usual.

Your choices are saved in the `.world` file, so every export of that world uses them. You don't need cheats turned on for the rules to be set.

To check a rule in game, type `/gamerule` followed by its name, for example `/gamerule randomTickSpeed`. This command does need cheats.

## Rules

These are the 45 rules for Minecraft 1.20.1. From Minecraft 1.21.11 the game rules have new names, and the plugin uses those when you choose 1.21.11 or later.

### World and time

| Setting | Game rule | Default | What it does |
|---|---|---|---|
| Time passes | `doDaylightCycle` | On | The day and night cycle runs. Off freezes the time of day. |
| Weather changes | `doWeatherCycle` | On | Off keeps the weather as it is. |
| Fire spreads | `doFireTick` | On | Fire spreads and burns out naturally. Off also stops lava setting things alight. |
| Random tick speed | `randomTickSpeed` | 3 | How fast crops grow, leaves decay and grass spreads. 0 stops it. High values cause lag. |
| Maximum snow layers | `snowAccumulationHeight` | 1 | How many layers of snow can build up while it snows. |
| Vines spread | `doVinesSpread` | On | Vines grow onto neighbouring blocks. |
| Water forms new sources | `waterSourceConversion` | On | Flowing water between two sources becomes a source. |
| Lava forms new sources | `lavaSourceConversion` | Off | Flowing lava surrounded by sources becomes a source. |

### Players

| Setting | Game rule | Default | What it does |
|---|---|---|---|
| Keep inventory after death | `keepInventory` | Off | Players keep their items and experience when they die. |
| Natural health regeneration | `naturalRegeneration` | On | Players regain health when they are not hungry. |
| Respawn immediately | `doImmediateRespawn` | Off | Skip the death screen. |
| Fall damage | `fallDamage` | On | Players are hurt by falling. |
| Fire damage | `fireDamage` | On | Players are hurt by fire and lava. |
| Drowning damage | `drowningDamage` | On | Players are hurt by drowning. |
| Freezing damage | `freezeDamage` | On | Players are hurt by powder snow. |
| Players who must sleep (%) | `playersSleepingPercentage` | 100 | The share of players who must sleep to skip the night. 0 needs one player. 101 means the night can't be skipped. |
| Spawn radius | `spawnRadius` | 10 | How far from the world spawn point players can appear. 0 is exactly on it. |
| Craft only unlocked recipes | `doLimitedCrafting` | Off | Players can only craft recipes they have unlocked. |
| Spectators generate terrain | `spectatorsGenerateChunks` | On | New chunks are created around players in Spectator mode. |
| Disable elytra speed check | `disableElytraMovementCheck` | Off | Stops the server pulling back fast elytra flyers. |

### Mob spawning

| Setting | Game rule | Default | What it does |
|---|---|---|---|
| Mobs spawn | `doMobSpawning` | On | Mobs spawn naturally. Spawners still work when this is off. |
| Phantoms | `doInsomnia` | On | Phantoms attack players who haven't slept. |
| Pillager patrols | `doPatrolSpawning` | On | Pillager patrols appear. |
| Wandering traders | `doTraderSpawning` | On | Wandering traders appear. |
| Wardens | `doWardenSpawning` | On | Wardens are summoned in the deep dark. |
| Disable raids | `disableRaids` | Off | Stops village raids. |

### Mob behaviour

| Setting | Game rule | Default | What it does |
|---|---|---|---|
| Mobs change blocks | `mobGriefing` | On | Creepers, endermen and others can break or move blocks. Off also stops villagers farming and sheep eating grass. |
| Universal anger | `universalAnger` | Off | Angered neutral mobs attack any nearby player. |
| Forgive dead players | `forgiveDeadPlayers` | On | Angered neutral mobs calm down when their target dies. |
| Entity cramming limit | `maxEntityCramming` | 24 | How many entities can share a space before they are hurt. 0 is no limit. |

### Drops

| Setting | Game rule | Default | What it does |
|---|---|---|---|
| Blocks drop items | `doTileDrops` | On | Broken blocks drop items. |
| Mobs drop loot | `doMobLoot` | On | Killed mobs drop items and experience. |
| Other entities drop items | `doEntityDrops` | On | Minecarts, boats, item frames and similar drop items. |
| Block explosions lose drops | `blockExplosionDropDecay` | On | Some drops are lost when beds or respawn anchors explode. |
| Mob explosions lose drops | `mobExplosionDropDecay` | On | Some drops are lost when creepers and other mobs explode. |
| TNT explosions lose drops | `tntExplosionDropDecay` | Off | Some drops are lost when TNT explodes. |

### Chat and commands

| Setting | Game rule | Default | What it does |
|---|---|---|---|
| Show command block output | `commandBlockOutput` | On | Command blocks report to operators. |
| Show command feedback | `sendCommandFeedback` | On | Commands show their result in chat. |
| Log operator commands | `logAdminCommands` | On | Operator commands are written to the server log. |
| Announce advancements | `announceAdvancements` | On | Advancements are shown in chat. |
| Show death messages | `showDeathMessages` | On | Deaths are shown in chat. |
| Block limit per command | `commandModificationBlockLimit` | 32768 | The most blocks one /fill or /clone can change. |
| Command chain limit | `maxCommandChainLength` | 65536 | The most commands one function or command block chain can run. |

### Miscellaneous

| Setting | Game rule | Default | What it does |
|---|---|---|---|
| Global sounds | `globalSoundEvents` | On | Some sounds, such as the Wither spawning, are heard everywhere. |
| Reduced debug info | `reducedDebugInfo` | Off | Hides coordinates and other details on the F3 screen. |

### Rules in other versions

These are not in 1.20.1, so they only appear when you choose a version that has them.

| Setting | Versions | Default | What it does |
|---|---|---|---|
| Fire spreads far from players | 1.21.5 to 1.21.10 | Off | Fire and lava also tick more than 8 chunks away from any player. |
| Fire spread distance from players | 1.21.11 and later | 128 | How close, in blocks, a player must be for fire to spread. -1 is any distance. Ignored when "Fire spreads" is off. |
| Spawn chunk radius | 1.20.5 to 1.21.8 | 2 | How many chunks around the spawn point stay loaded. |
| Players can hurt each other | 1.21.9 and later | On | Player versus player combat. |
| Locator bar | 1.21.6 and later | On | Show the direction of other players. |
| Ender pearls vanish on death | 1.20.2 and later | On | Thrown pearls disappear when the thrower dies. |
| Nether portals work | 1.21.9 and later | On | Players can use portals to enter the Nether. |
| Nether portal delay (ticks) | 1.20.3 and later | 80 | How long to stand in a portal outside Creative mode. 20 ticks is one second. |
| Disable player speed check | 1.21.2 and later | Off | Stops the server pulling back fast players. |
| Monsters spawn | 1.21.9 and later | On | Hostile mobs spawn. |
| Spawner blocks work | 1.21.9 and later | On | Monster spawner blocks create mobs. |
| Projectiles break blocks | 1.20.3 and later | On | Projectiles break blocks such as decorated pots and chorus flowers. |
| Command blocks work | 1.21.9 and later | On | Command blocks can run. |
| Command fork limit | 1.20.3 and later | 65536 | The most contexts one command can create. |
| TNT explodes | 1.21.5 and later | On | TNT can be lit and explode. |

## How it works

The plugin makes a small data pack, `WorldPainter-Game-Rules.zip`, and adds it to the world's data packs. You can see it on WorldPainter's Export screen. WorldPainter copies it into the map on export, and Minecraft sets the rules from it when the map loads.

Only rules you have changed from Minecraft's defaults are included. If nothing is changed, no data pack is added. Any other data packs you have added to the world are left alone.

## Limits

- The rules are only added by Export. WorldPainter doesn't copy data packs when merging into an existing map.
- The world's map format must be Minecraft 1.15 or later.
- Game rules added by mods are not listed.
- The Creative mode portal delay (1.20.3 and later) and the experimental maximum minecart speed (1.21.2 and later) are not included.

## Building

Open the project in IntelliJ, or run `mvn package`. The version number is set in `pom.xml`.
