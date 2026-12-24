package org.gamerules;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The choices for one world. Stored in the WorldPainter world as plain text, so that the .world file can still be opened
 * without this plugin.
 */
final class GameRuleSettings {
    GameRuleSettings(McVersion version) {
        this.version = version;
    }

    Object get(GameRule rule) {
        return values.getOrDefault(rule.id(), rule.defaultValue());
    }

    void set(GameRule rule, Object value) {
        if (rule.defaultValue().equals(value)) {
            values.remove(rule.id());
        } else {
            values.put(rule.id(), value);
        }
    }

    void clear() {
        values.clear();
    }

    /** The rules which exist in the chosen version and differ from Minecraft's default, in a fixed order. */
    Map<GameRule, Object> getChanges() {
        final Map<GameRule, Object> changes = new LinkedHashMap<>();
        final boolean fireOff = Boolean.FALSE.equals(get(GameRule.FIRE));
        for (GameRule rule: GameRule.ALL) {
            if (values.containsKey(rule.id()) && rule.isAvailableIn(version)
                    && (! (fireOff && rule.id().equals("fireSpreadRadius")))) {
                changes.put(rule, values.get(rule.id()));
            }
        }
        return changes;
    }

    String save() {
        final StringBuilder sb = new StringBuilder();
        sb.append("version=").append(version.name()).append('\n');
        sb.append("everyLoad=").append(everyLoad).append('\n');
        for (GameRule rule: GameRule.ALL) {
            if (values.containsKey(rule.id())) {
                sb.append(rule.id()).append('=').append(values.get(rule.id())).append('\n');
            }
        }
        return sb.toString();
    }

    static GameRuleSettings load(String str, McVersion defaultVersion) {
        final GameRuleSettings settings = new GameRuleSettings(defaultVersion);
        for (String line: str.split("\n")) {
            final int p = line.indexOf('=');
            if (p < 0) {
                continue;
            }
            final String key = line.substring(0, p), value = line.substring(p + 1).trim();
            if (key.equals("version")) {
                try {
                    settings.version = McVersion.valueOf(value);
                } catch (IllegalArgumentException e) {
                    // Saved by a different version of the plugin; keep the default
                }
            } else if (key.equals("everyLoad")) {
                settings.everyLoad = Boolean.parseBoolean(value);
            } else if (GameRule.BY_ID.containsKey(key)) {
                final GameRule rule = GameRule.BY_ID.get(key);
                settings.set(rule, rule.parse(value));
            }
        }
        return settings;
    }

    McVersion version;
    /** Whether to set the rules every time the map loads, rather than only the first time. */
    boolean everyLoad;
    private final Map<String, Object> values = new HashMap<>();
}
