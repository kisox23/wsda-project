package util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ConfigLoader {
    private static final Properties PROPERTIES = new Properties();

    static {
        // Prima prova un file esterno al WAR, specificato con CATALOGO_CONFIG
        // oppure presente nella directory di lavoro del processo.
        String configuredPath = System.getenv("CATALOGO_CONFIG");
        Path configPath = Path.of(
                configuredPath == null || configuredPath.isBlank()
                        ? "config.properties"
                        : configuredPath
        );

        boolean loaded = false;
        if (Files.isRegularFile(configPath)) {
            try (InputStream input = Files.newInputStream(configPath)) {
                PROPERTIES.load(input);
                loaded = true;
            } catch (IOException e) {
                throw new ExceptionInInitializerError(
                        "Impossibile leggere il file di configurazione: " + configPath
                );
            }
        }

        // Fallback utile per la consegna: il file locale puo stare in src/main/resources.
        if (!loaded) {
            try (InputStream input = ConfigLoader.class.getClassLoader()
                    .getResourceAsStream("config.properties")) {
                if (input != null) {
                    PROPERTIES.load(input);
                }
            } catch (IOException e) {
                throw new ExceptionInInitializerError(
                        "Impossibile leggere config.properties dalle risorse"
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