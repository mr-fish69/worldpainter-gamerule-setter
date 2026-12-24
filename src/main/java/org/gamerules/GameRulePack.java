package org.gamerules;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.gamerules.McVersion.*;

/** Creates the data pack which sets the game rules when Minecraft loads the map. */
final class GameRulePack {
    private GameRulePack() {
        // Prevent instantiation
    }

    static Map<String, String> createFiles(GameRuleSettings settings) {
        final McVersion version = settings.version;
        // Minecraft 1.21 renamed these directories
        final String function = version.atLeast(V1_21) ? "function" : "functions";
        final Map<String, String> files = new LinkedHashMap<>();
        files.put("pack.mcmeta", "{\n  \"pack\": {\n    " + formats(version) + ",\n"
                + "    \"description\": \"Game rules set in WorldPainter\"\n  }\n}\n");
        files.put("data/minecraft/tags/" + function + "/load.json", "{\n  \"values\": [\n    \"" + NS + ":load\"\n  ]\n}\n");

        files.put("data/" + NS + "/" + function + "/load.mcfunction", settings.everyLoad
                ? "function " + NS + ":apply\n"
                : "scoreboard objectives add " + NS + " dummy\n"
                + "execute unless score applied " + NS + " matches 1 run function " + NS + ":apply\n");

        // Minecraft rejects a whole function if one line is wrong, so each rule gets its own function: if a rule doesn't
        // exist in the version the map is opened in, only that rule is skipped
        final StringBuilder apply = new StringBuilder();
        if (! settings.everyLoad) {
            apply.append("scoreboard players set applied " + NS + " 1\n");
        }
        settings.getChanges().forEach((rule, value) -> {
            final String name = "rule/" + rule.id().toLowerCase(java.util.Locale.ROOT);
            apply.append("function " + NS + ":").append(name).append('\n');
            files.put("data/" + NS + "/" + function + "/" + name + ".mcfunction", "gamerule " + rule.toCommand(version, value) + "\n");
        });
        files.put("data/" + NS + "/" + function + "/apply.mcfunction", apply.toString());
        return files;
    }

    /** Create the zip file. The same settings always result in the same bytes. */
    static byte[] createZip(GameRuleSettings settings) {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            for (Map.Entry<String, String> file: createFiles(settings).entrySet()) {
                final ZipEntry entry = new ZipEntry(file.getKey());
                entry.setTimeLocal(java.time.LocalDateTime.of(2020, 1, 1, 0, 0));
                zip.putNextEntry(entry);
                zip.write(file.getValue().getBytes(UTF_8));
                zip.closeEntry();
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not create the data pack", e);
        }
        return bytes.toByteArray();
    }

    private static String formats(McVersion version) {
        if (version == V26_1) {
            return "\"min_format\": " + version.packFormat + ",\n    \"max_format\": 9999";
        } else if (version.atLeast(V1_21_9)) {
            return "\"min_format\": " + version.packFormat + ",\n    \"max_format\": " + version.packFormat;
        } else {
            return "\"pack_format\": " + version.packFormat;
        }
    }

    /** The namespace of the functions, and the name of the scoreboard objective (at most 16 characters). */
    static final String NS = "wp_gamerules";
}
