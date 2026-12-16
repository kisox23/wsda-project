package util;

import java.sql.*;

public class DBUtil {

    private static final String JDBC_URL = "jdbc:h2:file:~/products_db;AUTO_SERVER=TRUE";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASS = "";

    static {
        try {
            Class.forName("org.h2.Driver");
            initDatabase();
        } catch (Exception e) {
            throw new RuntimeException("Errore inizializzazione database H2", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASS);
    }

    private static void initDatabase() throws SQLException {
        String createTableSql = """
            CREATE TABLE IF NOT EXISTS products (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                category VARCHAR(50) NOT NULL,
                name VARCHAR(150) NOT NULL,
                description VARCHAR(500),
                price DOUBLE NOT NULL,
                brand VARCHAR(100),
                image VARCHAR(255),
                availability VARCHAR(50) NOT NULL,
                stock_quantity INT DEFAULT 10
            )
            """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSql);

            // Se la tabella è vuota, inserisce i prodotti iniziali per le 3 categorie
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM products");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("""
                    INSERT INTO products (id, category, name, description, price, brand, image, availability, stock_quantity) VALUES
                    (101, 'elettronica', 'Smartphone Pro Max', 'Display OLED da 6.7 pollici e tripla fotocamera.', 999.99, 'TechCorp', 'immagini/smartphone.jpg', 'Disponibile', 15),
                    (102, 'elettronica', 'Cuffie Wireless ANC', 'Cuffie Bluetooth con cancellazione attiva del rumore.', 149.50, 'SoundMaster', 'immagini/cuffie.jpg', 'Disponibile', 25),
                    (103, 'elettronica', 'Laptop UltraSlim 15', 'Notebook leggero con processore i7, 16GB RAM e SSD 512GB.', 849.00, 'CompTech', 'immagini/laptop.jpg', 'Disponibile', 8),
                    (104, 'elettronica', 'Smartwatch Sport', 'Orologio intelligente con GPS e cardiofrequenzimetro.', 199.99, 'FitTech', 'immagini/smartwatch.jpg', 'Esaurito', 0),
                    (105, 'elettronica', 'Monitor Gaming 4K', 'Monitor 27 pollici 4K HDR a 144Hz.', 389.90, 'ViewPro', 'immagini/monitor.jpg', 'Disponibile', 12),

                    (201, 'libri', 'Guida Completa a JavaScript e jQuery', 'Manuale pratico per frontend e AJAX.', 34.90, 'Edizioni Web', 'immagini/libro_js.jpg', 'Disponibile', 30),
                    (202, 'libri', 'Architetture Software e XML', 'Testo universitario sulla modellazione dati sul web.', 42.00, 'Academic Press', 'immagini/libro_xml.jpg', 'Disponibile', 20),
                    (203, 'libri', 'Il Signore degli Anelli', 'Edizione illustrata della trilogia fantasy.', 29.99, 'Bompiani', 'immagini/libro_lotr.jpg', 'Disponibile', 18),
                    (204, 'libri', 'Design Patterns per il Web', 'Guida ai pattern architetturali MVC e client-server.', 39.50, 'TechBooks', 'immagini/libro_patterns.jpg', 'Esaurito', 0),
                    (205, 'libri', 'Storia del Web Design', 'Evoluzione delle interfacce grafiche sul web.', 22.00, 'HistoryPress', 'immagini/libro_history.jpg', 'Disponibile', 14),

                    (301, 'abbigliamento', 'Giacca Tecnica Antivento', 'Giacca impermeabile traspirante per outdoor.', 89.90, 'NorthPeak', 'immagini/giacca.jpg', 'Disponibile', 10),
                    (302, 'abbigliamento', 'Sneakers Urban Run', 'Scarpe leggere con suola ammortizzata.', 74.50, 'StepFast', 'immagini/scarpe.jpg', 'Disponibile', 22),
                    (303, 'abbigliamento', 'Felpa con Cappuccio Cotton', 'Felpa 100% cotone organico.', 45.00, 'BasicWear', 'immagini/felpa.jpg', 'Disponibile', 35),
                    (304, 'abbigliamento', 'Zaino Porta PC 15"', 'Zaino ergonomico resistente all acqua.', 59.99, 'UrbanGear', 'immagini/zaino.jpg', 'Disponibile', 16),
                    (305, 'abbigliamento', 'Cappello Beanie Lana', 'Berretto invernale lavorato a maglia.', 19.90, 'WarmStyle', 'immagini/cappello.jpg', 'Esaurito', 0)
                    """);
            }
        }
    }
}