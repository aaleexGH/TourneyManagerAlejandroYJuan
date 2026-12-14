/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import tourneymanager.modelo.Torneo;
import java.util.List;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author Alejandro y Juan
 */
public class TorneosTableModel extends AbstractTableModel {

    public static final int COLUMNA_FECHA = 2;

    private static final String[] COLUMNAS = {"Nombre", "Juego", "Fecha", "Premio", "Online"};

    private List<Torneo> torneos;
    private Map<Integer, String> juegos;

    public TorneosTableModel(List<Torneo> torneos, Map<Integer, String> juegos) {
        this.torneos = torneos;
        this.juegos = juegos;
    }

    public void setTorneos(List<Torneo> torneos, Map<Integer, String> juegos) {
        this.torneos = torneos;
        this.juegos = juegos;
        fireTableDataChanged();
    }

    public Torneo getTorneo(int fila) {
        return torneos.get(fila);
    }

    @Override
    public int getRowCount() {
        return torneos.size();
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
        Torneo torneo = torneos.get(fila);
        return switch (columna) {
            case 0 ->
                torneo.getNombre();
            case 1 ->
                juegos.get(torneo.getJuegoId());
            case 2 ->
                torneo.getFecha();
            case 3 ->
                String.format("%.2f €", torneo.getPremio());
            case 4 ->
                torneo.isOnline() ? "Sí" : "No";
            default ->
                "";
        };
    }
}
