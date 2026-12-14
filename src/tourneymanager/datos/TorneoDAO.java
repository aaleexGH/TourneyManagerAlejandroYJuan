/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.datos;

import tourneymanager.modelo.Torneo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Alejandro y Juan
 */
public class TorneoDAO {

    public List<Torneo> listar() {
        List<Torneo> lista = new ArrayList<>();
        String sql = "SELECT * FROM torneo ORDER BY fecha";

        try (Connection conexion = DatabaseManager.getConnection(); Statement sentencia = conexion.createStatement(); ResultSet resultado = sentencia.executeQuery(sql)) {
            while (resultado.next()) {
                lista.add(mapear(resultado));
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return lista;
    }

    public List<Torneo> buscar(String texto) {
        List<Torneo> lista = new ArrayList<>();
        String sql = "SELECT * FROM torneo WHERE LOWER(nombre) LIKE ? ORDER BY fecha";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, "%" + texto.toLowerCase() + "%");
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

    public Torneo obtener(int id) {
        String sql = "SELECT * FROM torneo WHERE id = ?";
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

    public int insertar(Torneo torneo) {
        String sql = "INSERT INTO torneo(nombre, juego_id, fecha, premio, online) VALUES(?,?,?,?,?)";

        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, torneo.getNombre());
            sentencia.setInt(2, torneo.getJuegoId());
            sentencia.setString(3, torneo.getFecha());
            sentencia.setDouble(4, torneo.getPremio());
            sentencia.setInt(5, torneo.isOnline() ? 1 : 0);
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    torneo.setId(claves.getInt(1));
                    return torneo.getId();
                }
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return -1;
    }

    public boolean actualizar(Torneo torneo) {
        String sql = "UPDATE torneo SET nombre=?, juego_id=?, fecha=?, premio=?, online=? WHERE id=?";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, torneo.getNombre());
            sentencia.setInt(2, torneo.getJuegoId());
            sentencia.setString(3, torneo.getFecha());
            sentencia.setDouble(4, torneo.getPremio());
            sentencia.setInt(5, torneo.isOnline() ? 1 : 0);
            sentencia.setInt(6, torneo.getId());
            return sentencia.executeUpdate() > 0;
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM torneo WHERE id = ?";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return false;
    }

    public int contar() {
        String sql = "SELECT COUNT(*) FROM torneo";
        try (Connection conexion = DatabaseManager.getConnection(); Statement sentencia = conexion.createStatement(); ResultSet resultado = sentencia.executeQuery(sql)) {
            if (resultado.next()) {
                return resultado.getInt(1);
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return 0;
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
