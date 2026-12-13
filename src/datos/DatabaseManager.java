/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.File;
import modelo.Juego;
import modelo.Rol;
import java.util.List;

/**
 *
 * @author aleja
 */
public class DatabaseManager {

    private static String ruta = System.getProperty("user.home") + "/.tourneymanager/tourneymanager.db";

    private static final String SQL_JUEGO = """
            CREATE TABLE IF NOT EXISTS juego (
              id      INTEGER PRIMARY KEY AUTOINCREMENT,
              nombre  TEXT    NOT NULL UNIQUE
            );
            """;

    private static final String SQL_ROL = """
            CREATE TABLE IF NOT EXISTS rol (
              id      INTEGER PRIMARY KEY AUTOINCREMENT,
              nombre  TEXT    NOT NULL UNIQUE
            );
            """;

    private static final String SQL_EQUIPO = """
            CREATE TABLE IF NOT EXISTS equipo (
              id         INTEGER PRIMARY KEY AUTOINCREMENT,
              nombre     TEXT    NOT NULL UNIQUE,
              ciudad     TEXT    NOT NULL,
              fundacion  INTEGER NOT NULL CHECK (fundacion BETWEEN 1990 AND 2100),
              logo       TEXT
            );
            """;

    private static final String SQL_TORNEO = """
            CREATE TABLE IF NOT EXISTS torneo (
              id        INTEGER PRIMARY KEY AUTOINCREMENT,
              nombre    TEXT    NOT NULL,
              juego_id  INTEGER NOT NULL REFERENCES juego(id) ON DELETE RESTRICT,
              fecha     TEXT    NOT NULL,                       -- AAAA-MM-DD
              premio    REAL    NOT NULL CHECK (premio >= 0),
              online    INTEGER NOT NULL DEFAULT 0 CHECK (online IN (0,1))
            );
            """;

    private static final String SQL_INSCRIPCION = """
            CREATE TABLE IF NOT EXISTS inscripcion (
              id         INTEGER PRIMARY KEY AUTOINCREMENT,
              equipo_id  INTEGER NOT NULL REFERENCES equipo(id) ON DELETE CASCADE,
              torneo_id  INTEGER NOT NULL REFERENCES torneo(id) ON DELETE CASCADE,
              posicion   INTEGER CHECK (posicion IS NULL OR posicion >= 1),   -- NULL = aún no se ha jugado
              UNIQUE (equipo_id, torneo_id)
            );
            """;

    private static final String SQL_JUGADOR = """
            CREATE TABLE IF NOT EXISTS jugador (
              id         INTEGER PRIMARY KEY AUTOINCREMENT,
              equipo_id  INTEGER NOT NULL REFERENCES equipo(id) ON DELETE CASCADE,
              rol_id     INTEGER NOT NULL REFERENCES rol(id) ON DELETE RESTRICT,
              nick       TEXT    NOT NULL UNIQUE,
              nombre     TEXT    NOT NULL,
              edad       INTEGER NOT NULL CHECK (edad BETWEEN 14 AND 60)
            );
            """;

    public static void setRutaBD(String ruta) {
        DatabaseManager.ruta = ruta;
    }

    public static Connection getConnection() throws SQLException {
        Connection conexion = DriverManager.getConnection("jdbc:sqlite:" + ruta);
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON");
        }
        return conexion;
    }

    public static void inicializar() {

        new File(ruta).getParentFile().mkdirs();

        try (Connection conexion = getConnection(); Statement sentencia = conexion.createStatement()) {
            sentencia.execute(SQL_JUEGO);
            sentencia.execute(SQL_ROL);
            sentencia.execute(SQL_EQUIPO);
            sentencia.execute(SQL_TORNEO);
            sentencia.execute(SQL_INSCRIPCION);
            sentencia.execute(SQL_JUGADOR);
        } catch (SQLException error) {
            System.err.println("Error: " + error.getMessage());
        }
        cargarDatosPrueba();
    }

    private static void cargarDatosPrueba() {
        JuegoDAO juegoDAO = new JuegoDAO();
        if (juegoDAO.contar() == 0) {
            juegoDAO.insertar(new Juego("League of Legends"));
            juegoDAO.insertar(new Juego("Valorant"));
            juegoDAO.insertar(new Juego("Rocket League"));
            juegoDAO.insertar(new Juego("EA Sports FC"));
            juegoDAO.insertar(new Juego("Fortnite"));
        }

        RolDAO rolDAO = new RolDAO();
        if (rolDAO.contar() == 0) {
            rolDAO.insertar(new Rol("Capitán"));
            rolDAO.insertar(new Rol("Titular"));
            rolDAO.insertar(new Rol("Suplente"));
            rolDAO.insertar(new Rol("Entrenador"));
        }

        EquipoDAO equipoDAO = new EquipoDAO();
        TorneoDAO torneoDAO = new TorneoDAO();
        if (equipoDAO.contar() > 0 || torneoDAO.contar() > 0) {
            return;
        }

        List<Juego> juegos = juegoDAO.listar();
        List<Rol> roles = rolDAO.listar();
        if (juegos.size() < 5 || roles.size() < 4) {
            return;
        }
    }
}
