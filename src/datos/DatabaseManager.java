/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 *
 * @author aleja
 */
public class DatabaseManager {

    private static String ruta = System.getProperty("user.home") + "/.tourneymanager/tourneymanager.db";

    public static void setRutaBD(String ruta) {
        DatabaseManager.ruta = ruta;
    }

    public static Connection getConnection() throws SQLException {
        Connection conexion = DriverManager.getConnection("jdbc:sqlite:" + ruta);
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON");
        }
        return conexion;
    }
}
