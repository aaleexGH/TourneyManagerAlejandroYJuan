/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.datos;

import tourneymanager.modelo.Juego;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Alejandro y Juan
 */
public class JuegoDAO {

    // Ordenar juegos por ID
    public List<Juego> listar() {
        List<Juego> lista = new ArrayList<>();
        String sql = "SELECT * FROM juego ORDER BY id";
        try (Connection conexion = DatabaseManager.getConnection(); Statement sentencia = conexion.createStatement(); ResultSet resultado = sentencia.executeQuery(sql)) {
            while (resultado.next()) {
                lista.add(mapear(resultado));
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return lista;
    }

    // Obtener juego por ID
    public Juego obtener(int id) {
        String sql = "SELECT * FROM juego WHERE id = ?";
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

    // Insertar Juego
    public int insertar(Juego juego) {
        String sql = "INSERT INTO juego(nombre) VALUES(?)";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, juego.getNombre());
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    juego.setId(claves.getInt(1)); 
                    return juego.getId();
                }
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return -1;
    }

    // Actualizar juego por ID
    public boolean actualizar(Juego juego) {
        String sql = "UPDATE juego SET nombre=? WHERE id=?";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, juego.getNombre());
            sentencia.setInt(2, juego.getId());
            return sentencia.executeUpdate() > 0;
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return false;
    }

    // Eliminar juego por ID
    public boolean eliminar(int id) {
        if (enUso(id)) {
            return false;
        }
        String sql = "DELETE FROM juego WHERE id = ?";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return false;
    }

    // Contar numero total de juegos
    public int contar() {
        String sql = "SELECT COUNT(*) FROM juego";
        try (Connection conexion = DatabaseManager.getConnection(); Statement sentencia = conexion.createStatement(); ResultSet resultado = sentencia.executeQuery(sql)) {
            if (resultado.next()) {
                return resultado.getInt(1);
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return 0;
    }

    // Saber si hay algun juego con torneo.
    public boolean enUso(int id) {
        String sql = "SELECT COUNT(*) FROM torneo WHERE juego_id = ?";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1) > 0;
                }
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return true; 
    }

    // Funcion de mapear
    private Juego mapear(ResultSet resultado) throws SQLException {
        Juego juego = new Juego();
        juego.setId(resultado.getInt("id"));
        juego.setNombre(resultado.getString("nombre"));
        return juego;
    }
}
