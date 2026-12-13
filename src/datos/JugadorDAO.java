/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package datos;

import modelo.Jugador;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author aleja
 */
public class JugadorDAO {

    // Ordenar jugadores por idequipo y nick
    public List<Jugador> listar() {
        List<Jugador> lista = new ArrayList<>();
        String sql = "SELECT * FROM jugador ORDER BY equipo_id, nick";
        try (Connection conexion = DatabaseManager.getConnection(); Statement sentencia = conexion.createStatement(); ResultSet resultado = sentencia.executeQuery(sql)) {
            while (resultado.next()) {
                lista.add(mapear(resultado));
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return lista;
    }

    // Buscar juagaodres por nick o nombre y ordenarlos por equipo y nick
    public List<Jugador> buscar(String texto) {
        List<Jugador> lista = new ArrayList<>();
        String sql = "SELECT * FROM jugador WHERE LOWER(nick) LIKE ? OR LOWER(nombre) LIKE ? ORDER BY equipo_id, nick";
        String patron = "%" + texto.toLowerCase() + "%";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, patron);
            sentencia.setString(2, patron);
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

    // Mostrar jugadores de un equipo por ID ordenados por Nick
    public List<Jugador> listarPorEquipo(int equipoId) {
        List<Jugador> lista = new ArrayList<>();
        String sql = "SELECT * FROM jugador WHERE equipo_id = ? ORDER BY nick";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, equipoId);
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

    // Mostrar jugador por ID
    public Jugador obtener(int id) {
        String sql = "SELECT * FROM jugador WHERE id = ?";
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

    // Funcion mapear
    private Jugador mapear(ResultSet resultado) throws SQLException {
        Jugador jugador = new Jugador();
        jugador.setId(resultado.getInt("id"));
        jugador.setEquipoId(resultado.getInt("equipo_id"));
        jugador.setRolId(resultado.getInt("rol_id"));
        jugador.setNick(resultado.getString("nick"));
        jugador.setNombre(resultado.getString("nombre"));
        jugador.setEdad(resultado.getInt("edad"));
        return jugador;
    }
}
