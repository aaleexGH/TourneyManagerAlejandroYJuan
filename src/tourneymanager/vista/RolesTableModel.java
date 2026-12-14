/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import tourneymanager.modelo.Rol;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author Alejandro y Juan
 */
public class RolesTableModel extends AbstractTableModel {

    private static final String[] COLUMNAS = {"Id", "Nombre"};

    private List<Rol> roles;

    public RolesTableModel(List<Rol> roles) {
        this.roles = roles;
    }

    public void setRoles(List<Rol> roles) {
        this.roles = roles;
        fireTableDataChanged();
    }

    public Rol getRol(int fila) {
        return roles.get(fila);
    }

    @Override
    public int getRowCount() {
        return roles.size();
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
        Rol rol = roles.get(fila);
        return switch (columna) {
            case 0 ->
                rol.getId();
            case 1 ->
                rol.getNombre();
            default ->
                "";
        };
    }
}
