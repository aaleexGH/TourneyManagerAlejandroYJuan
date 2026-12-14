/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.datos;

import tourneymanager.modelo.Equipo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Alejandro y Juan
 */
public class EquipoDAO {

    // Listar equipos por nombre
    public List<Equipo> listar() {
        List<Equipo> lista = new ArrayList<>();
        String sql = "SELECT * FROM equipo ORDER BY nombre";
        try (Connection conexion = DatabaseManager.getConnection(); Statement sentencia = conexion.createStatement(); ResultSet resultado = sentencia.executeQuery(sql)) {
            while (resultado.next()) {
                lista.add(mapear(resultado));
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return lista;
    }

    // Buscar por nombre o ciudad y ordenar por nombre
    public List<Equipo> buscar(String texto) {
        List<Equipo> lista = new ArrayList<>();
        String sql = "SELECT * FROM equipo WHERE LOWER(nombre) LIKE ? OR LOWER(ciudad) LIKE ? ORDER BY nombre";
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

    // Obtener equipo por ID
    public Equipo obtener(int id) {
        String sql = "SELECT * FROM equipo WHERE id = ?";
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

    // Insertar Equipo
    public int insertar(Equipo equipo) {
        String sql = "INSERT INTO equipo(nombre, ciudad, fundacion, logo) VALUES(?,?,?,?)";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, equipo.getNombre());
            sentencia.setString(2, equipo.getCiudad());
            sentencia.setInt(3, equipo.getFundacion());
            sentencia.setString(4, equipo.getLogo());
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    equipo.setId(claves.getInt(1));
                    return equipo.getId();
                }
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return -1;
    }

    // Actualizar equipo por ID
    public boolean actualizar(Equipo equipo) {
        String sql = "UPDATE equipo SET nombre=?, ciudad=?, fundacion=?, logo=? WHERE id=?";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, equipo.getNombre());
            sentencia.setString(2, equipo.getCiudad());
            sentencia.setInt(3, equipo.getFundacion());
            sentencia.setString(4, equipo.getLogo());
            sentencia.setInt(5, equipo.getId());
            return sentencia.executeUpdate() > 0;
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return false;
    }

    // Eliminar equipo
    public boolean eliminar(int id) {
        String sql = "DELETE FROM equipo WHERE id = ?";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return false;
    }

    // Contar numero equipos
    public int contar() {
        String sql = "SELECT COUNT(*) FROM equipo";
        try (Connection conexion = DatabaseManager.getConnection(); Statement sentencia = conexion.createStatement(); ResultSet resultado = sentencia.executeQuery(sql)) {
            if (resultado.next()) {
                return resultado.getInt(1);
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return 0;
    }

    // Funcion Mapear
    private Equipo mapear(ResultSet resultado) throws SQLException {
        Equipo equipo = new Equipo();
        equipo.setId(resultado.getInt("id"));
        equipo.setNombre(resultado.getString("nombre"));
        equipo.setCiudad(resultado.getString("ciudad"));
        equipo.setFundacion(resultado.getInt("fundacion"));
        equipo.setLogo(resultado.getString("logo"));
        return equipo;
    }
}
