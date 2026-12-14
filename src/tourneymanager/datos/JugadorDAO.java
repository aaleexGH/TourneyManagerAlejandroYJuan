/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.datos;

import tourneymanager.modelo.Jugador;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Alejandro y Juan
 */
public class JugadorDAO {

    public static final int MAX_JUGADORES = 7;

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

    // Insertar jugador
    public int insertar(Jugador jugador) {
        if (contarPorEquipo(jugador.getEquipoId()) >= MAX_JUGADORES) {
            return -1;
        }
        String sql = "INSERT INTO jugador(equipo_id, rol_id, nick, nombre, edad) VALUES(?,?,?,?,?)";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, jugador.getEquipoId());
            sentencia.setInt(2, jugador.getRolId());
            sentencia.setString(3, jugador.getNick());
            sentencia.setString(4, jugador.getNombre());
            sentencia.setInt(5, jugador.getEdad());
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    jugador.setId(claves.getInt(1));
                    return jugador.getId();
                }
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return -1;
    }

    // actualizar jugador por id
    public boolean actualizar(Jugador jugador) {
        String sql = "UPDATE jugador SET equipo_id=?, rol_id=?, nick=?, nombre=?, edad=? WHERE id=?";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, jugador.getEquipoId());
            sentencia.setInt(2, jugador.getRolId());
            sentencia.setString(3, jugador.getNick());
            sentencia.setString(4, jugador.getNombre());
            sentencia.setInt(5, jugador.getEdad());
            sentencia.setInt(6, jugador.getId());
            return sentencia.executeUpdate() > 0;
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return false;
    }

    // Eliminar jugador por ID
    public boolean eliminar(int id) {
        String sql = "DELETE FROM jugador WHERE id = ?";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return false;
    }

    // COntar numero de jugadores
    public int contar() {
        String sql = "SELECT COUNT(*) FROM jugador";
        try (Connection conexion = DatabaseManager.getConnection(); Statement sentencia = conexion.createStatement(); ResultSet resultado = sentencia.executeQuery(sql)) {
            if (resultado.next()) {
                return resultado.getInt(1);
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return 0;
    }

    // Contar jugadores por equipo
    public int contarPorEquipo(int equipoId) {
        String sql = "SELECT COUNT(*) FROM jugador WHERE equipo_id = ?";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, equipoId);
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
