/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.datos;

import tourneymanager.modelo.Inscripcion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Alejandro y Juan
 */
public class InscripcionDAO {

    public static final int MAX_EQUIPOS = 16;

    private final EstadisticasDAO estadisticasDAO = new EstadisticasDAO();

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

    public int insertar(Inscripcion inscripcion) {

        if (estadisticasDAO.equiposInscritos(inscripcion.getTorneoId()) >= MAX_EQUIPOS) {
            return -1;
        }
        if (posicionOcupada(inscripcion)) {
            return -1;
        }

        String sql = "INSERT INTO inscripcion(equipo_id, torneo_id, posicion) VALUES(?,?,?)";

        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, inscripcion.getEquipoId());
            sentencia.setInt(2, inscripcion.getTorneoId());

            if (inscripcion.getPosicion() == null) {
                sentencia.setNull(3, Types.INTEGER);
            } else {
                sentencia.setInt(3, inscripcion.getPosicion());
            }
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    inscripcion.setId(claves.getInt(1));
                    return inscripcion.getId();
                }
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return -1;
    }

    public boolean actualizar(Inscripcion inscripcion) {
        if (posicionOcupada(inscripcion)) {
            return false;
        }

        String sql = "UPDATE inscripcion SET equipo_id=?, torneo_id=?, posicion=? WHERE id=?";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, inscripcion.getEquipoId());
            sentencia.setInt(2, inscripcion.getTorneoId());
            if (inscripcion.getPosicion() == null) {
                sentencia.setNull(3, Types.INTEGER);
            } else {
                sentencia.setInt(3, inscripcion.getPosicion());
            }
            sentencia.setInt(4, inscripcion.getId());
            return sentencia.executeUpdate() > 0;
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM inscripcion WHERE id = ?";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return false;
    }

    public int contar() {
        String sql = "SELECT COUNT(*) FROM inscripcion";
        try (Connection conexion = DatabaseManager.getConnection(); Statement sentencia = conexion.createStatement(); ResultSet resultado = sentencia.executeQuery(sql)) {
            if (resultado.next()) {
                return resultado.getInt(1);
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return 0;
    }

    public boolean posicionOcupada(Inscripcion inscripcion) {
        if (inscripcion.getPosicion() == null) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM inscripcion WHERE torneo_id = ? AND posicion = ? AND id <> ?";
        try (Connection conexion = DatabaseManager.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, inscripcion.getTorneoId());
            sentencia.setInt(2, inscripcion.getPosicion());
            sentencia.setInt(3, inscripcion.getId());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1) > 0;
                }
            }
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        return false;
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
