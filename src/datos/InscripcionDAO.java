/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package datos;

import modelo.Inscripcion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author aleja
 */
public class InscripcionDAO {

    public List<Inscripcion> listar() {
        List<Inscripcion> lista = new ArrayList<>();
        String sql = "SELECT * FROM inscripcion ORDER BY torneo_id, posicion IS NULL, posicion";

        try (Connection conexion = DatabaseManager.getConnection(); Statement sentencia = conexion.createStatement(); ResultSet resultado = sentencia.executeQuery(sql)) {
            while (resultado.next()) {
                lista.add(mapear(resultado));
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return lista;
    }

    public List<Inscripcion> listarPorEquipo(int equipoId) {
        return listarPor("SELECT * FROM inscripcion WHERE equipo_id = ? ORDER BY torneo_id", equipoId);
    }

    public List<Inscripcion> listarPorTorneo(int torneoId) {
        return listarPor("SELECT * FROM inscripcion WHERE torneo_id = ? ORDER BY posicion IS NULL, posicion", torneoId);
    }

    public Inscripcion obtener(int id) {
        String sql = "SELECT * FROM inscripcion WHERE id = ?";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return mapear(resultado);
                }
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return null;
    }

    private List<Inscripcion> listarPor(String sql, int valor) {
        List<Inscripcion> lista = new ArrayList<>();
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, valor);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lista.add(mapear(resultado));
                }
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return lista;
    }

    private Inscripcion mapear(ResultSet resultado) throws SQLException {
        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setId(resultado.getInt("id"));
        inscripcion.setEquipoId(resultado.getInt("equipo_id"));
        inscripcion.setTorneoId(resultado.getInt("torneo_id"));
        int posicion = resultado.getInt("posicion");

        if (resultado.wasNull()) {
            inscripcion.setPosicion(null);
        } else {
            inscripcion.setPosicion(posicion);
        }
        return inscripcion;
    }
}
