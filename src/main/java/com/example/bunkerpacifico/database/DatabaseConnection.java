package com.example.bunkerpacifico.database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    //ejemplo: "jdbc:mysql://localhost:3306/tienda_fx" en url local
    // solo cambiar los "" segun el servidor que quiera utilizar

    private static final String URL="jdbc:mysql://localhost:3306/tienda_fx";

    private static final String USER ="root";

    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException
    {
        return DriverManager.getConnection(URL,USER,PASSWORD);
    }
}
