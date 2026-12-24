package org.gamerules;

import org.pepsoft.util.AttributeKey;
import org.pepsoft.worldpainter.Configuration;
import org.pepsoft.worldpainter.World2;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/** Connects the settings and the data pack to a WorldPainter world. */
final class WorldGameRules {
    private WorldGameRules() {
        // Prevent instantiation
    }

    /** Get the settings stored in a world, or null if there are none. */
    static GameRuleSettings load(World2 world) {
        final String str = world.getAttribute(SETTINGS).orElse(null);
        return (str != null) ? GameRuleSettings.load(str, McVersion.defaultFor(world.getPlatform().id)) : null;
    }

    /** Store the settings in a world and attach the matching data pack, or detach it if there is nothing to set. */
    static void apply(World2 world, GameRuleSettings settings) throws IOException {
        final boolean changes = ! settings.getChanges().isEmpty();
        final File pack = changes ? writePack(settings) : null;
        attach(world, pack);
        world.setAttribute(SETTINGS, settings.save());
    }

    static boolean isAttached(World2 world) {
        return (world.getDataPacks() != null) && world.getDataPacks().stream().anyMatch(WorldGameRules::isOurs);
    }

    /**
     * Recreate the data pack if a world refers to it but the file is missing, for instance because the world came from
     * another computer. If the user removed the pack on the Export screen that is left alone.
     */
    static void repair(World2 world) throws IOException {
        if (! isAttached(world) || world.getDataPacks().stream().noneMatch(file -> isOurs(file) && (! file.isFile()))) {
            return;
        }
        final GameRuleSettings settings = load(world);
        if ((settings != null) && (! settings.getChanges().isEmpty())) {
            final File pack = writePack(settings);
            if (! world.getDataPacks().contains(pack)) {
                attach(world, pack);
            }
        }
    }

    private static void attach(World2 world, File pack) {
        final List<File> packs = new ArrayList<>();
        if (world.getDataPacks() != null) {
            world.getDataPacks().stream().filter(file -> ! isOurs(file)).forEach(packs::add);
        }
        if (pack != null) {
            packs.add(pack);
        }
        world.setDataPacks(packs.isEmpty() ? null : packs);
    }

    /**
     * The directory is named after the contents, so a file never changes once it is written. That way copies of a world
     * can't affect each other.
     */
    private static File writePack(GameRuleSettings settings) throws IOException {
        final byte[] zip = GameRulePack.createZip(settings);
        final File dir = new File(Configuration.getConfigDir(), "gamerules" + File.separator + hash(zip)).getAbsoluteFile();
        final File file = new File(dir, FILE_NAME);
        if ((! file.isFile()) || (file.length() != zip.length)) {
            Files.createDirectories(dir.toPath());
            Files.write(file.toPath(), zip);
        }
        return file;
    }

    private static boolean isOurs(File file) {
        return file.getName().equals(FILE_NAME);
    }

    private static String hash(byte[] bytes) {
        try {
            final byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            final StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                sb.append(String.format("%02x", digest[i]));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e); // Every Java runtime has SHA-256
        }
    }

    static final String FILE_NAME = "WorldPainter-Game-Rules.zip";
    private static final AttributeKey<String> SETTINGS = new AttributeKey<>("org.gamerules.settings");
}
