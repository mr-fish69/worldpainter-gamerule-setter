package org.gamerules;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.gamerules.McVersion.*;

/**
 * A game rule. The default is a {@link Boolean} or an {@link Integer}, which also determines the type.
 *
 * @param id       The name up to 1.21.10. Also the key under which the value is stored.
 * @param newName  The name from 1.21.11.
 * @param inverted Whether the rule means the opposite from 1.21.11 (disableRaids became raids).
 * @param since    The first version which has the rule.
 * @param until    The first version which no longer has the rule, or null.
 */
record GameRule(String id, String newName, boolean inverted, String category, String label, String description,
                Object defaultValue, int min, int max, McVersion since, McVersion until) {

    boolean isAvailableIn(McVersion version) {
        return version.atLeast(since) && ((until == null) || (! version.atLeast(until)));
    }

    boolean isBoolean() {
        return defaultValue instanceof Boolean;
    }

    String nameIn(McVersion version) {
        return version.atLeast(V1_21_11) ? newName : id;
    }

    /** Parse and range check a stored value. Returns the default if it is not valid. */
    Object parse(String str) {
        if (isBoolean()) {
            return "true".equals(str) ? Boolean.TRUE : "false".equals(str) ? Boolean.FALSE : defaultValue;
        }
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(str)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** The arguments for /gamerule which set this rule to a value. */
    String toCommand(McVersion version, Object value) {
        if (version.atLeast(V1_21_11)) {
            if (this == FIRE) {
                // There is no on/off rule for fire any more, only a radius
                return newName + " 0";
            } else if (inverted) {
                return newName + " " + (! (Boolean) value);
            }
        }
        return nameIn(version) + " " + value;
    }

    private static GameRule bool(String category, String id, String newName, boolean defaultValue, McVersion since, String label, String description) {
        return new GameRule(id, newName, false, category, label, description, defaultValue, 0, 0, since, null);
    }

    private static GameRule inverted(String category, String id, String newName, McVersion since, String label, String description) {
        return new GameRule(id, newName, true, category, label, description, false, 0, 0, since, null);
    }

    private static GameRule number(String category, String id, String newName, int defaultValue, int min, int max, McVersion since, McVersion until, String label, String description) {
        return new GameRule(id, newName, false, category, label, description, defaultValue, min, max, since, until);
    }

    private static final int MAX = Integer.MAX_VALUE;
    private static final String WORLD = "World and time", PLAYER = "Players", SPAWNING = "Mob spawning", MOBS = "Mob behaviour",
            DROPS = "Drops", CHAT = "Chat and commands", MISC = "Miscellaneous";

    static final GameRule FIRE = bool(WORLD, "doFireTick", "fire_spread_radius_around_player", true, V1_15, "Fire spreads", "Fire spreads and burns out naturally. Off also stops lava setting things alight.");

    static final List<GameRule> ALL = List.of(
            bool(WORLD, "doDaylightCycle", "advance_time", true, V1_15, "Time passes", "The day and night cycle runs. Off freezes the time of day."),
            bool(WORLD, "doWeatherCycle", "advance_weather", true, V1_15, "Weather changes", "Off keeps the weather as it is."),
            FIRE,
            new GameRule("allowFireTicksAwayFromPlayer", "", false, WORLD, "Fire spreads far from players", "Fire and lava also tick more than 8 chunks away from any player.", false, 0, 0, V1_21_5, V1_21_11),
            number(WORLD, "fireSpreadRadius", "fire_spread_radius_around_player", 128, -1, MAX, V1_21_11, null, "Fire spread distance from players", "How close, in blocks, a player must be for fire to spread. -1 is any distance. Ignored when \"Fire spreads\" is off."),
            number(WORLD, "randomTickSpeed", "random_tick_speed", 3, 0, MAX, V1_15, null, "Random tick speed", "How fast crops grow, leaves decay and grass spreads. 0 stops it. High values cause lag."),
            number(WORLD, "snowAccumulationHeight", "max_snow_accumulation_height", 1, 0, 8, V1_19_3, null, "Maximum snow layers", "How many layers of snow can build up while it snows."),
            bool(WORLD, "doVinesSpread", "spread_vines", true, V1_19_4, "Vines spread", "Vines grow onto neighbouring blocks."),
            bool(WORLD, "waterSourceConversion", "water_source_conversion", true, V1_19_3, "Water forms new sources", "Flowing water between two sources becomes a source."),
            bool(WORLD, "lavaSourceConversion", "lava_source_conversion", false, V1_19_3, "Lava forms new sources", "Flowing lava surrounded by sources becomes a source."),
            number(WORLD, "spawnChunkRadius", "", 2, 0, 32, V1_20_5, V1_21_9, "Spawn chunk radius", "How many chunks around the spawn point stay loaded."),

            bool(PLAYER, "keepInventory", "keep_inventory", false, V1_15, "Keep inventory after death", "Players keep their items and experience when they die."),
            bool(PLAYER, "naturalRegeneration", "natural_health_regeneration", true, V1_15, "Natural health regeneration", "Players regain health when they are not hungry."),
            bool(PLAYER, "doImmediateRespawn", "immediate_respawn", false, V1_15, "Respawn immediately", "Skip the death screen."),
            bool(PLAYER, "fallDamage", "fall_damage", true, V1_15, "Fall damage", "Players are hurt by falling."),
            bool(PLAYER, "fireDamage", "fire_damage", true, V1_15, "Fire damage", "Players are hurt by fire and lava."),
            bool(PLAYER, "drowningDamage", "drowning_damage", true, V1_15, "Drowning damage", "Players are hurt by drowning."),
            bool(PLAYER, "freezeDamage", "freeze_damage", true, V1_17, "Freezing damage", "Players are hurt by powder snow."),
            bool(PLAYER, "pvp", "pvp", true, V1_21_9, "Players can hurt each other", "Player versus player combat."),
            number(PLAYER, "playersSleepingPercentage", "players_sleeping_percentage", 100, 0, 101, V1_17, null, "Players who must sleep (%)", "The share of players who must sleep to skip the night. 0 needs one player. 101 means the night can't be skipped."),
            number(PLAYER, "spawnRadius", "respawn_radius", 10, 0, MAX, V1_15, null, "Spawn radius", "How far from the world spawn point players can appear. 0 is exactly on it."),
            bool(PLAYER, "locatorBar", "locator_bar", true, V1_21_6, "Locator bar", "Show the direction of other players."),
            bool(PLAYER, "doLimitedCrafting", "limited_crafting", false, V1_15, "Craft only unlocked recipes", "Players can only craft recipes they have unlocked."),
            bool(PLAYER, "enderPearlsVanishOnDeath", "ender_pearls_vanish_on_death", true, V1_20_2, "Ender pearls vanish on death", "Thrown pearls disappear when the thrower dies."),
            bool(PLAYER, "allowEnteringNetherUsingPortals", "allow_entering_nether_using_portals", true, V1_21_9, "Nether portals work", "Players can use portals to enter the Nether."),
            number(PLAYER, "playersNetherPortalDefaultDelay", "players_nether_portal_default_delay", 80, 0, MAX, V1_20_3, null, "Nether portal delay (ticks)", "How long to stand in a portal outside Creative mode. 20 ticks is one second."),
            bool(PLAYER, "spectatorsGenerateChunks", "spectators_generate_chunks", true, V1_15, "Spectators generate terrain", "New chunks are created around players in Spectator mode."),
            inverted(PLAYER, "disableElytraMovementCheck", "elytra_movement_check", V1_15, "Disable elytra speed check", "Stops the server pulling back fast elytra flyers."),
            inverted(PLAYER, "disablePlayerMovementCheck", "player_movement_check", V1_21_2, "Disable player speed check", "Stops the server pulling back fast players."),

            bool(SPAWNING, "doMobSpawning", "spawn_mobs", true, V1_15, "Mobs spawn", "Mobs spawn naturally. Spawners still work when this is off."),
            bool(SPAWNING, "spawnMonsters", "spawn_monsters", true, V1_21_9, "Monsters spawn", "Hostile mobs spawn."),
            bool(SPAWNING, "spawnerBlocksEnabled", "spawner_blocks_work", true, V1_21_9, "Spawner blocks work", "Monster spawner blocks create mobs."),
            bool(SPAWNING, "doInsomnia", "spawn_phantoms", true, V1_15, "Phantoms", "Phantoms attack players who haven't slept."),
            bool(SPAWNING, "doPatrolSpawning", "spawn_patrols", true, V1_15, "Pillager patrols", "Pillager patrols appear."),
            bool(SPAWNING, "doTraderSpawning", "spawn_wandering_traders", true, V1_15, "Wandering traders", "Wandering traders appear."),
            bool(SPAWNING, "doWardenSpawning", "spawn_wardens", true, V1_19, "Wardens", "Wardens are summoned in the deep dark."),
            inverted(SPAWNING, "disableRaids", "raids", V1_15, "Disable raids", "Stops village raids."),

            bool(MOBS, "mobGriefing", "mob_griefing", true, V1_15, "Mobs change blocks", "Creepers, endermen and others can break or move blocks. Off also stops villagers farming and sheep eating grass."),
            bool(MOBS, "universalAnger", "universal_anger", false, V1_16, "Universal anger", "Angered neutral mobs attack any nearby player."),
            bool(MOBS, "forgiveDeadPlayers", "forgive_dead_players", true, V1_16, "Forgive dead players", "Angered neutral mobs calm down when their target dies."),
            number(MOBS, "maxEntityCramming", "max_entity_cramming", 24, 0, MAX, V1_15, null, "Entity cramming limit", "How many entities can share a space before they are hurt. 0 is no limit."),

            bool(DROPS, "doTileDrops", "block_drops", true, V1_15, "Blocks drop items", "Broken blocks drop items."),
            bool(DROPS, "doMobLoot", "mob_drops", true, V1_15, "Mobs drop loot", "Killed mobs drop items and experience."),
            bool(DROPS, "doEntityDrops", "entity_drops", true, V1_15, "Other entities drop items", "Minecarts, boats, item frames and similar drop items."),
            bool(DROPS, "blockExplosionDropDecay", "block_explosion_drop_decay", true, V1_19_3, "Block explosions lose drops", "Some drops are lost when beds or respawn anchors explode."),
            bool(DROPS, "mobExplosionDropDecay", "mob_explosion_drop_decay", true, V1_19_3, "Mob explosions lose drops", "Some drops are lost when creepers and other mobs explode."),
            bool(DROPS, "tntExplosionDropDecay", "tnt_explosion_drop_decay", false, V1_19_3, "TNT explosions lose drops", "Some drops are lost when TNT explodes."),
            bool(DROPS, "projectilesCanBreakBlocks", "projectiles_can_break_blocks", true, V1_20_3, "Projectiles break blocks", "Projectiles break blocks such as decorated pots and chorus flowers."),

            bool(CHAT, "commandBlockOutput", "command_block_output", true, V1_15, "Show command block output", "Command blocks report to operators."),
            bool(CHAT, "sendCommandFeedback", "send_command_feedback", true, V1_15, "Show command feedback", "Commands show their result in chat."),
            bool(CHAT, "logAdminCommands", "log_admin_commands", true, V1_15, "Log operator commands", "Operator commands are written to the server log."),
            bool(CHAT, "announceAdvancements", "show_advancement_messages", true, V1_15, "Announce advancements", "Advancements are shown in chat."),
            bool(CHAT, "showDeathMessages", "show_death_messages", true, V1_15, "Show death messages", "Deaths are shown in chat."),
            bool(CHAT, "commandBlocksEnabled", "command_blocks_work", true, V1_21_9, "Command blocks work", "Command blocks can run."),
            number(CHAT, "commandModificationBlockLimit", "max_block_modifications", 32768, 1, MAX, V1_19_4, null, "Block limit per command", "The most blocks one /fill or /clone can change."),
            number(CHAT, "maxCommandForkCount", "max_command_forks", 65536, 1, MAX, V1_20_3, null, "Command fork limit", "The most contexts one command can create."),
            number(CHAT, "maxCommandChainLength", "max_command_sequence_length", 65536, 1, MAX, V1_15, null, "Command chain limit", "The most commands one function or command block chain can run."),

            bool(MISC, "globalSoundEvents", "global_sound_events", true, V1_19_3, "Global sounds", "Some sounds, such as the Wither spawning, are heard everywhere."),
            bool(MISC, "reducedDebugInfo", "reduced_debug_info", false, V1_15, "Reduced debug info", "Hides coordinates and other details on the F3 screen."),
            bool(MISC, "tntExplodes", "tnt_explodes", true, V1_21_5, "TNT explodes", "TNT can be lit and explode.")
    );

    static final Map<String, GameRule> BY_ID = new LinkedHashMap<>();
    static {
        ALL.forEach(rule -> BY_ID.put(rule.id, rule));
    }
}
