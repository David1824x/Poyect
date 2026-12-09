package com.rednova.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    private static final String DATABASE = "RedNova";
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=" + DATABASE
            + ";encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa"; // Cambia por tu usuario de SQL Server si usas otro
    private static final String PASSWORD = "RedNova#123"; // <-- Pon aquí tu contraseña de SQL Server

    public static Connection conectar() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver JDBC de SQL Server: " + e.getMessage());
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}