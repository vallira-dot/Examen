package com.example.bunkerpacifico.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Conecta a MySQL o MariaDB por JDBC usando variables de entorno o valores por defecto. */
public final class DatabaseConnection {
    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("MYSQL_URL", "jdbc:mysql://localhost:3306/bunker_fx");
        String usuario = System.getenv().getOrDefault("MYSQL_USER", "root");
        String clave = System.getenv().getOrDefault("MYSQL_PASSWORD", "");
        return DriverManager.getConnection(url, usuario, clave);
    }

    // Método main solo para probar que la conexión funciona
    public static void main(String[] args) {
        try (Connection conexion = DatabaseConnection.getConnection()) {
            System.out.println("¡Conexión exitosa a MySQL!");
        } catch (SQLException e) {
            System.out.println("Error al conectar: " + e.getMessage());
        }
    }
}

