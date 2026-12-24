# Game Rules – WorldPainter plugin

Sets Minecraft's game rules for a world inside WorldPainter, so they are already in place when you first open the exported map.

| Item | Value |
|---|---|
| Version | 1.0.0 |
| WorldPainter | Built for 2.27.1 |
| Java | 17 |
| Minecraft | 1.15.2 and later, chosen in the plugin's window (1.20.1 by default for the 1.19 - 1.20.4 map format) |

## Installing

You must use Dude's plugin loader to use this plugin.

## Using it

1. Open your world and press the **Game Rules** button at the bottom of the Tools panel.
2. Choose the Minecraft version you will play the map in. The list shows only the rules that version has.
3. Change the rules you want. Changed rules are shown in bold. Hover over a rule to see what it does and its default.
4. Press OK, save the world and export it as usual.

The choices are saved in the `.world` file, so every export of that world gets them.

**Set the rules again every time the map is opened** is off by default: the rules are set once, and you can change them in game afterwards. Turn it on to have them put back each time.

## How it works

The plugin creates a small data pack, `WorldPainter-Game-Rules.zip`, and adds it to the world's data packs, which you can see on the Export screen. The game rules are set when Minecraft loads the map. Cheats don't need to be on.

## Limits

- Only Export is supported. WorldPainter doesn't copy data packs when merging into an existing map.
- The map format must be Minecraft 1.15 or later.
- Not included: the Creative mode portal delay, and the maximum minecart speed (it only exists with an experiment turned on).
- Game rules added by mods are not listed.

## Building

Run `mvn package`. The version number is set in `pom.xml` only.
