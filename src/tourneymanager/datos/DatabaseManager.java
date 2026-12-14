/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.File;
import tourneymanager.modelo.Juego;
import tourneymanager.modelo.Rol;
import java.util.List;
import tourneymanager.modelo.Equipo;
import tourneymanager.modelo.Jugador;
import tourneymanager.modelo.Inscripcion;
import tourneymanager.modelo.Torneo;
import java.time.LocalDate;

/**
 *
 * @author Alejandro y Juan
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

        int t1 = equipoDAO.insertar(new Equipo("T1", "Seúl", 2004, null));
        int genG = equipoDAO.insertar(new Equipo("Gen.G", "Seúl", 2017, null));
        int g2 = equipoDAO.insertar(new Equipo("G2 Esports", "Berlín", 2014, null));
        int fnatic = equipoDAO.insertar(new Equipo("Fnatic", "Londres", 2004, null));
        int vitality = equipoDAO.insertar(new Equipo("Team Vitality", "París", 2013, null));
        int karmine = equipoDAO.insertar(new Equipo("Karmine Corp", "París", 2020, null));
        int koi = equipoDAO.insertar(new Equipo("Movistar KOI", "Barcelona", 2021, null));
        int heretics = equipoDAO.insertar(new Equipo("Team Heretics", "Madrid", 2016, null));

        int capitan = roles.get(0).getId();
        int titular = roles.get(1).getId();
        int entrenador = roles.get(3).getId();
        JugadorDAO jugadorDAO = new JugadorDAO();
        jugadorDAO.insertar(new Jugador(t1, capitan, "Faker", "Lee Sang-hyeok", 30));
        jugadorDAO.insertar(new Jugador(t1, titular, "Doran", "Choi Hyeon-joon", 26));
        jugadorDAO.insertar(new Jugador(t1, titular, "Oner", "Mun Hyeon-jun", 23));
        jugadorDAO.insertar(new Jugador(t1, titular, "Gumayusi", "Lee Min-hyeong", 24));
        jugadorDAO.insertar(new Jugador(t1, titular, "Keria", "Ryu Min-seok", 24));
        jugadorDAO.insertar(new Jugador(t1, entrenador, "kkOma", "Kim Jeong-gyun", 36));
        jugadorDAO.insertar(new Jugador(genG, capitan, "Chovy", "Jeong Ji-hoon", 25));
        jugadorDAO.insertar(new Jugador(genG, titular, "Kiin", "Kim Gi-in", 27));
        jugadorDAO.insertar(new Jugador(genG, titular, "Canyon", "Kim Geon-bu", 25));
        jugadorDAO.insertar(new Jugador(genG, titular, "Ruler", "Park Jae-hyuk", 27));
        jugadorDAO.insertar(new Jugador(genG, titular, "Duro", "Ju Min-gyu", 24));
        jugadorDAO.insertar(new Jugador(g2, capitan, "Caps", "Rasmus Winther", 27));
        jugadorDAO.insertar(new Jugador(g2, titular, "BrokenBlade", "Sergen Çelik", 26));
        jugadorDAO.insertar(new Jugador(g2, titular, "SkewMond", "Rudy Semaan", 22));
        jugadorDAO.insertar(new Jugador(g2, titular, "Hans Sama", "Steven Liv", 27));
        jugadorDAO.insertar(new Jugador(g2, titular, "Labrov", "Labros Papoutsakis", 24));
        jugadorDAO.insertar(new Jugador(g2, entrenador, "Dylan Falco", "Dylan Falco", 33));
        jugadorDAO.insertar(new Jugador(fnatic, capitan, "Razork", "Iván Martín Díaz", 26));
        jugadorDAO.insertar(new Jugador(fnatic, titular, "Oscarinin", "Óscar Muñoz Jiménez", 23));
        jugadorDAO.insertar(new Jugador(fnatic, titular, "Upset", "Elias Lipp", 26));
        jugadorDAO.insertar(new Jugador(fnatic, titular, "Mikyx", "Mihael Mehle", 28));
        jugadorDAO.insertar(new Jugador(vitality, capitan, "Vetheo", "Vincent Berrié", 24));
        jugadorDAO.insertar(new Jugador(vitality, titular, "Carzzy", "Matyáš Orság", 25));
        jugadorDAO.insertar(new Jugador(vitality, titular, "Hylissang", "Zdravets Galabov", 31));
        jugadorDAO.insertar(new Jugador(karmine, capitan, "Targamas", "Raphaël Crabbé", 26));
        jugadorDAO.insertar(new Jugador(karmine, titular, "Canna", "Kim Chang-dong", 26));
        jugadorDAO.insertar(new Jugador(karmine, titular, "Yike", "Martin Sundelin", 26));
        jugadorDAO.insertar(new Jugador(karmine, titular, "Vladi", "Vladimiros Kourtidis", 21));
        jugadorDAO.insertar(new Jugador(karmine, titular, "Caliste", "Caliste Henry-Hennebert", 20));
        jugadorDAO.insertar(new Jugador(koi, capitan, "Elyoya", "Javier Prades Batalla", 26));
        jugadorDAO.insertar(new Jugador(koi, titular, "Myrwn", "Alex Pastor Villarejo", 25));
        jugadorDAO.insertar(new Jugador(koi, titular, "Jojopyun", "Joseph Joon Pyun", 21));
        jugadorDAO.insertar(new Jugador(koi, titular, "Supa", "David Martínez García", 24));
        jugadorDAO.insertar(new Jugador(koi, titular, "Alvaro", "Álvaro Fernández del Amo", 23));
        jugadorDAO.insertar(new Jugador(heretics, capitan, "Perkz", "Luka Perković", 28));
        jugadorDAO.insertar(new Jugador(heretics, titular, "Jankos", "Marcin Jankowski", 31));
        jugadorDAO.insertar(new Jugador(heretics, titular, "Flakked", "Víctor Lirola Tortosa", 27));
        jugadorDAO.insertar(new Jugador(heretics, titular, "Kaiser", "Norman Kaiser", 28));
        jugadorDAO.insertar(new Jugador(heretics, titular, "Evi", "Shunsuke Murase", 31));

        int leagueOfLegends = juegos.get(0).getId();
        int valorant = juegos.get(1).getId();
        int rocketLeague = juegos.get(2).getId();
        int eaSportsFc = juegos.get(3).getId();
        LocalDate hoy = LocalDate.now();
        int ewc = torneoDAO.insertar(new Torneo("Esports World Cup", leagueOfLegends, hoy.minusDays(70).toString(), 1500000, false));
        int masters = torneoDAO.insertar(new Torneo("VCT Masters", valorant, hoy.minusDays(40).toString(), 1000000, false));
        int lecFinals = torneoDAO.insertar(new Torneo("LEC Season Finals", leagueOfLegends, hoy.minusDays(15).toString(), 250000, false));
        int fcProOpen = torneoDAO.insertar(new Torneo("FC Pro Open", eaSportsFc, hoy.plusDays(3).toString(), 100000, true));
        int rlcs = torneoDAO.insertar(new Torneo("RLCS Major", rocketLeague, hoy.plusDays(30).toString(), 300000, false));
        int worlds = torneoDAO.insertar(new Torneo("Worlds", leagueOfLegends, hoy.plusDays(60).toString(), 5000000, false));

        InscripcionDAO inscripcionDAO = new InscripcionDAO();
        inscripcionDAO.insertar(new Inscripcion(t1, ewc, 1));
        inscripcionDAO.insertar(new Inscripcion(genG, ewc, 2));
        inscripcionDAO.insertar(new Inscripcion(g2, ewc, 3));
        inscripcionDAO.insertar(new Inscripcion(karmine, ewc, 4));
        inscripcionDAO.insertar(new Inscripcion(fnatic, ewc, 5));
        inscripcionDAO.insertar(new Inscripcion(t1, masters, 1));
        inscripcionDAO.insertar(new Inscripcion(g2, masters, 2));
        inscripcionDAO.insertar(new Inscripcion(heretics, masters, 3));
        inscripcionDAO.insertar(new Inscripcion(fnatic, masters, 4));
        inscripcionDAO.insertar(new Inscripcion(vitality, masters, 5));
        inscripcionDAO.insertar(new Inscripcion(g2, lecFinals, 1));
        inscripcionDAO.insertar(new Inscripcion(koi, lecFinals, 2));
        inscripcionDAO.insertar(new Inscripcion(karmine, lecFinals, 3));
        inscripcionDAO.insertar(new Inscripcion(fnatic, lecFinals, 4));
        inscripcionDAO.insertar(new Inscripcion(vitality, lecFinals, 5));
        inscripcionDAO.insertar(new Inscripcion(fnatic, fcProOpen, null));
        inscripcionDAO.insertar(new Inscripcion(g2, fcProOpen, null));
        inscripcionDAO.insertar(new Inscripcion(heretics, fcProOpen, null));
        inscripcionDAO.insertar(new Inscripcion(koi, fcProOpen, null));
        inscripcionDAO.insertar(new Inscripcion(vitality, rlcs, null));
        inscripcionDAO.insertar(new Inscripcion(karmine, rlcs, null));
        inscripcionDAO.insertar(new Inscripcion(g2, rlcs, null));
        inscripcionDAO.insertar(new Inscripcion(t1, worlds, null));
        inscripcionDAO.insertar(new Inscripcion(genG, worlds, null));
        inscripcionDAO.insertar(new Inscripcion(g2, worlds, null));

    }
}
