/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import tourneymanager.modelo.Jugador;
import java.util.List;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author Alejandro y Juan
 */
public class JugadoresTableModel extends AbstractTableModel {

    private static final String[] COLUMNAS = {"Nick", "Nombre", "Rol", "Edad"};

    private List<Jugador> jugadores;
    private Map<Integer, String> roles;

    public JugadoresTableModel(List<Jugador> jugadores, Map<Integer, String> roles) {
        this.jugadores = jugadores;
        this.roles = roles;
    }

    public void setJugadores(List<Jugador> jugadores, Map<Integer, String> roles) {
        this.jugadores = jugadores;
        this.roles = roles;
        fireTableDataChanged();
    }

    public Jugador getJugador(int fila) {
        return jugadores.get(fila);
    }

    @Override
    public int getRowCount() {
        return jugadores.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {
        return false;
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Jugador jugador = jugadores.get(fila);
        return switch (columna) {
            case 0 ->
                jugador.getNick();
            case 1 ->
                jugador.getNombre();
            case 2 ->
                roles.get(jugador.getRolId());
            case 3 ->
                jugador.getEdad();
            default ->
                "";
        };
    }
}
