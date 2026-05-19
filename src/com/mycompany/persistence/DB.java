package com.mycompany.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DB {
    private static final String url;
    private static final String user;
    private static final String pass;

    static {
        String host = System.getenv().getOrDefault("DB_HOST", "localhost");
        String port = System.getenv().getOrDefault("DB_PORT", "3306");
        String db = System.getenv().getOrDefault("DB_NAME", "flota_vehicular");
        user = System.getenv().getOrDefault("DB_USER", "root");
        pass = System.getenv().getOrDefault("DB_PASS", "");
        url = String.format("jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC", host,
                port, db);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Warning: MySQL JDBC driver not found: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, pass);
    }

    public static void initSchema() {
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS vehiculos ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "placa VARCHAR(100) UNIQUE NOT NULL,"
                    + "vin VARCHAR(100),"
                    + "marca VARCHAR(100),"
                    + "modelo VARCHAR(100),"
                    + "anio INT,"
                    + "color VARCHAR(50),"
                    + "kilometraje DOUBLE,"
                    + "tipo VARCHAR(50),"
                    + "propietario VARCHAR(255),"
                    + "fecha_registro DATE,"
                    + "estado VARCHAR(50),"
                    + "fotografia TEXT,"
                    + "cilindrada DOUBLE,"
                    + "combustible VARCHAR(50),"
                    + "transmision VARCHAR(50)"
                    + ")");

            // Tabla mantenimientos
            s.executeUpdate("CREATE TABLE IF NOT EXISTS mantenimientos ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "vehiculo_id INT,"
                    + "fecha DATE,"
                    + "proximo_mantenimiento DATE,"
                    + "tipo VARCHAR(50),"
                    + "descripcion TEXT,"
                    + "servicios TEXT,"
                    + "costo DOUBLE,"
                    + "taller VARCHAR(255),"
                    + "responsable VARCHAR(255),"
                    + "estado VARCHAR(50),"
                    + "kilometraje_actual DOUBLE,"
                    + "FOREIGN KEY (vehiculo_id) REFERENCES vehiculos(id) ON DELETE CASCADE"
                    + ")");

            // Tabla seguros
            s.executeUpdate("CREATE TABLE IF NOT EXISTS seguros ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "vehiculo_id INT,"
                    + "compania VARCHAR(255),"
                    + "numero_poliza VARCHAR(255),"
                    + "fecha_inicio DATE,"
                    + "fecha_vencimiento DATE,"
                    + "tipo VARCHAR(100),"
                    + "prima DOUBLE,"
                    + "estado VARCHAR(50),"
                    + "cobertura TEXT,"
                    + "limite DOUBLE,"
                    + "contacto_asegurador VARCHAR(255),"
                    + "telefono_asegurador VARCHAR(50),"
                    + "FOREIGN KEY (vehiculo_id) REFERENCES vehiculos(id) ON DELETE CASCADE"
                    + ")");
        } catch (SQLException e) {
            System.err.println("Warning: Failed to initialize DB schema: " + e.getMessage());
        }
    }
}
