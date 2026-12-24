package org.gamerules;

import org.pepsoft.worldpainter.operations.Operation;
import org.pepsoft.worldpainter.plugins.AbstractPlugin;
import org.pepsoft.worldpainter.plugins.OperationProvider;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Properties;

/** Plugin entry point; named in the org.pepsoft.worldpainter.plugins resource. */
@SuppressWarnings("unused") // Instantiated by WorldPainter
public class GameRulesPlugin extends AbstractPlugin implements OperationProvider {
    public GameRulesPlugin() {
        super("Game Rules", loadVersion());
    }

    @Override
    public List<Operation> getOperations() {
        return operations;
    }

    private static String loadVersion() {
        final Properties properties = new Properties();
        try (InputStream in = GameRulesPlugin.class.getResourceAsStream("/org.gamerules.properties")) {
            properties.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Could not read the plugin version", e);
        }
        return properties.getProperty("version");
    }

    private final List<Operation> operations = List.of(new GameRulesOperation());
}
