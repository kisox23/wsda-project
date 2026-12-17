package util;

import java.io.InputStream;
import java.util.Properties;

public class ConfigLoader {
    private static final Properties props = new Properties();

    static {
        try (InputStream in = ConfigLoader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new RuntimeException("File config.properties non trovato in src/main/resources");
            }
            props.load(in);
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la lettura di config.properties", e);
        }
    }

    public static String get(String key) {
        return props.getProperty(key);
    }
}