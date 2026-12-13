/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package datos;

import java.sql.*;

/**
 *
 * @author aleja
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
}
