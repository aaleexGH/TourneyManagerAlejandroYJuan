/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.datos;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 *
 * @author Alejandro y Juan
 */
public class EstadisticasDAO {

    public int equiposInscritos(int torneoId) {
        String sql = "SELECT COUNT(*) FROM inscripcion WHERE torneo_id = ?";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, torneoId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1);
                }
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return 0;
    }

    public double premioTotal() {
        String sql = "SELECT SUM(premio) FROM torneo";
        try (Connection conexion = DatabaseManager.getConnection(); Statement sentencia = conexion.createStatement(); ResultSet resultado = sentencia.executeQuery(sql)) {
            if (resultado.next()) {
                return resultado.getDouble(1);
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return 0.0;
    }

    public Map<String, Integer> ranking() {
        Map<String, Integer> ranking = new LinkedHashMap<>();
        String sql = "SELECT e.nombre, "
                + "SUM(CASE i.posicion WHEN 1 THEN 10 WHEN 2 THEN 6 WHEN 3 THEN 4 ELSE 1 END) AS puntos "
                + "FROM inscripcion i JOIN equipo e ON e.id = i.equipo_id "
                + "WHERE i.posicion IS NOT NULL "
                + "GROUP BY e.id, e.nombre "
                + "ORDER BY puntos DESC, e.nombre";
        try (Connection conexion = DatabaseManager.getConnection(); Statement sentencia = conexion.createStatement(); ResultSet resultado = sentencia.executeQuery(sql)) {
            while (resultado.next()) {
                ranking.put(resultado.getString("nombre"), resultado.getInt("puntos"));
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return ranking;
    }

}
