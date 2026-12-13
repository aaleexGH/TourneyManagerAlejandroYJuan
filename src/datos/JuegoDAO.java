/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package datos;

import modelo.Juego;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author aleja
 */

public class JuegoDAO {

    // Ordenar juegos por ID
    public List<Juego> listar() {
        List<Juego> lista = new ArrayList<>();
        String sql = "SELECT * FROM juego ORDER BY id";
        try (Connection conexion = DatabaseManager.getConnection();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {
            while (resultado.next()) lista.add(mapear(resultado));
        } catch (SQLException error) { System.err.println("Error: " + error.getMessage()); }
        return lista;
    }

    // Obtener juego por ID
    public Juego obtener(int id) {
        String sql = "SELECT * FROM juego WHERE id = ?";
        try (Connection conexion = DatabaseManager.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) return mapear(resultado);
            }
        } catch (SQLException error) { System.err.println("Error: " + error.getMessage()); }
        return null;
    }

    // Funcion de mapear
    private Juego mapear(ResultSet resultado) throws SQLException {
        Juego juego = new Juego();
        juego.setId(resultado.getInt("id"));
        juego.setNombre(resultado.getString("nombre"));
        return juego;
    }
}
