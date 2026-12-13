/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package datos;

import modelo.Torneo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author aleja
 */
public class TorneoDAO {

    public List<Torneo> listar() {
        List<Torneo> lista = new ArrayList<>();
        String sql = "SELECT * FROM torneo ORDER BY fecha";
       
        try (Connection conexion = DatabaseManager.getConnection();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {
            while (resultado.next()) lista.add(mapear(resultado));
        } catch (SQLException error) { System.err.println("Error: " + error.getMessage()); }
        return lista;
    }

    
    public List<Torneo> buscar(String texto) {
        List<Torneo> lista = new ArrayList<>();
        String sql = "SELECT * FROM torneo WHERE LOWER(nombre) LIKE ? ORDER BY fecha";
        try (Connection conexion = DatabaseManager.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, "%" + texto.toLowerCase() + "%");
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) lista.add(mapear(resultado));
            }
        } catch (SQLException error) { System.err.println("Error: " + error.getMessage()); }
        return lista;
    }

    
    public Torneo obtener(int id) {
        String sql = "SELECT * FROM torneo WHERE id = ?";
        try (Connection conexion = DatabaseManager.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) return mapear(resultado);
            }
        } catch (SQLException error) { System.err.println("Error: " + error.getMessage()); }
        return null;
    }

    
    private Torneo mapear(ResultSet resultado) throws SQLException {
        Torneo torneo = new Torneo();
        torneo.setId(resultado.getInt("id"));
        torneo.setNombre(resultado.getString("nombre"));
        torneo.setJuegoId(resultado.getInt("juego_id"));
        torneo.setFecha(resultado.getString("fecha"));
        torneo.setPremio(resultado.getDouble("premio"));
        torneo.setOnline(resultado.getInt("online") == 1);   
        return torneo;
    }
}
