/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import tourneymanager.modelo.Equipo;
import java.io.File;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author Alejandro y Juan
 */
public class EquiposTableModel extends AbstractTableModel {

    private static final String[] COLUMNAS = {"Nombre", "Ciudad", "Fundación", "Logo"};

    private List<Equipo> equipos;

    public EquiposTableModel(List<Equipo> equipos) {
        this.equipos = equipos;
    }

    public void setEquipos(List<Equipo> equipos) {
        this.equipos = equipos;
        fireTableDataChanged();
    }

    public Equipo getEquipo(int fila) {
        return equipos.get(fila);
    }

    @Override
    public int getRowCount() {
        return equipos.size();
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
        Equipo equipo = equipos.get(fila);
        return switch (columna) {
            case 0 ->
                equipo.getNombre();
            case 1 ->
                equipo.getCiudad();
            case 2 ->
                equipo.getFundacion();
            case 3 ->
                equipo.getLogo() == null ? "" : new File(equipo.getLogo()).getName();
            default ->
                "";
        };
    }
}
