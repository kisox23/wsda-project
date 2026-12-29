package util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ConfigLoader {
    private static final Properties PROPERTIES = new Properties();

    static {
        // La configurazione reale resta fuori dal repository e dal WAR.
        // Per indicare un percorso diverso usare CATALOGO_CONFIG.
        String configuredPath = System.getenv("CATALOGO_CONFIG");
        Path configPath = Path.of(
                configuredPath == null || configuredPath.isBlank()
                        ? "config.properties"
                        : configuredPath
        );

        if (Files.isRegularFile(configPath)) {
            try (InputStream input = Files.newInputStream(configPath)) {
                PROPERTIES.load(input);
            } catch (IOException e) {
                throw new ExceptionInInitializerError(
                        "Impossibile leggere il file di configurazione: " + configPath
                );
            }
        }
    }

    private ConfigLoader() {}

    public static String get(String key) {
        return getOrDefault(key, null);
    }

    public static String getOrDefault(String key, String defaultValue) {
        String environmentVariable = switch (key) {
            case "db.url" -> "DB_URL";
            case "db.user" -> "DB_USER";
            case "db.password" -> "DB_PASSWORD";
            case "admin.username" -> "ADMIN_USERNAME";
            case "admin.password" -> "ADMIN_PASSWORD";
            default -> null;
        };

        if (environmentVariable != null) {
            String environmentValue = System.getenv(environmentVariable);
            if (environmentValue != null) {
                return environmentValue;
            }
        }

        return PROPERTIES.getProperty(key, defaultValue);
    }
}