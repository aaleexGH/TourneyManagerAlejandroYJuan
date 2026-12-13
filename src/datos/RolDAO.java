/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package datos;

import modelo.Rol;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author aleja
 */
public class RolDAO {

    // Ordenar Rol por ID
    public List<Rol> listar() {
        List<Rol> lista = new ArrayList<>();
        String sql = "SELECT * FROM rol ORDER BY id";
        try (Connection conexion = DatabaseManager.getConnection();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {
            while (resultado.next()) lista.add(mapear(resultado));
        } catch (SQLException error) { System.err.println("Error: " + error.getMessage()); }
        return lista;
    }

    // Obtener rol por ID
    public Rol obtener(int id) {
        String sql = "SELECT * FROM rol WHERE id = ?";
        try (Connection conexion = DatabaseManager.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) return mapear(resultado);
            }
        } catch (SQLException error) { System.err.println("Error: " + error.getMessage()); }
        return null;
    }

    // Funcion de Mapear
    private Rol mapear(ResultSet resultado) throws SQLException {
        Rol rol = new Rol();
        rol.setId(resultado.getInt("id"));
        rol.setNombre(resultado.getString("nombre"));
        return rol;
    }
}
