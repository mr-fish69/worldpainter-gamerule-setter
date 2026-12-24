package org.gamerules;

import org.pepsoft.worldpainter.Dimension;
import org.pepsoft.worldpainter.Platform;
import org.pepsoft.worldpainter.World2;
import org.pepsoft.worldpainter.WorldPainterView;
import org.pepsoft.worldpainter.operations.AbstractGlobalOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

/** The button on the Tools panel. */
public class GameRulesOperation extends AbstractGlobalOperation {
    public GameRulesOperation() {
        super("Game Rules", "Set the game rules of the exported map", "worldgamerules");
    }

    @Override
    public void setView(WorldPainterView view) {
        super.setView(view);
        if (view != null) {
            view.addPropertyChangeListener("dimension", event -> repairPack());
        }
    }

    @Override
    public void invoke() {
        final Window parent = SwingUtilities.getWindowAncestor(getView());
        final World2 world = getWorld();
        if (world == null) {
            JOptionPane.showMessageDialog(parent, "Open or create a world first.", "Game Rules", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        final Platform platform = world.getPlatform();
        if (! platform.capabilities.contains(Platform.Capability.DATA_PACKS)) {
            JOptionPane.showMessageDialog(parent, "The map format of this world (" + platform.displayName + ") doesn't support data packs,\nwhich this plugin needs. Choose Minecraft 1.15 or later as the map format.", "Game Rules", JOptionPane.WARNING_MESSAGE);
            return;
        }

        GameRuleSettings settings = WorldGameRules.load(world);
        final boolean detached = (settings != null) && (! settings.getChanges().isEmpty()) && (! WorldGameRules.isAttached(world));
        if (settings == null) {
            settings = new GameRuleSettings(McVersion.defaultFor(platform.id));
        }
        final GameRulesDialog dialog = new GameRulesDialog(parent, settings, platform.id, platform.displayName, detached);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            try {
                WorldGameRules.apply(world, settings);
            } catch (IOException e) {
                logger.error("Could not write game rules data pack", e);
                JOptionPane.showMessageDialog(parent, "The game rules could not be saved:\n" + e.getMessage(), "Game Rules", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void repairPack() {
        final World2 world = getWorld();
        if (world != null) {
            try {
                WorldGameRules.repair(world);
            } catch (IOException | RuntimeException e) {
                // Don't get in the way of opening the world
                logger.error("Could not recreate game rules data pack", e);
            }
        }
    }

    private World2 getWorld() {
        final Dimension dimension = getDimension();
        return (dimension != null) ? dimension.getWorld() : null;
    }

    private static final Logger logger = LoggerFactory.getLogger(GameRulesOperation.class);
}
