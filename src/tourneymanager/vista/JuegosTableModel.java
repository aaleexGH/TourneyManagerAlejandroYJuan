/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import tourneymanager.modelo.Juego;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author Alejandro y Juan
 */
public class JuegosTableModel extends AbstractTableModel {

    private static final String[] COLUMNAS = {"Id", "Nombre"};

    private List<Juego> juegos;

    public JuegosTableModel(List<Juego> juegos) {
        this.juegos = juegos;
    }

    public void setJuegos(List<Juego> juegos) {
        this.juegos = juegos;
        fireTableDataChanged();
    }

    public Juego getJuego(int fila) {
        return juegos.get(fila);
    }

    @Override
    public int getRowCount() {
        return juegos.size();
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
        Juego juego = juegos.get(fila);
        return switch (columna) {
            case 0 ->
                juego.getId();
            case 1 ->
                juego.getNombre();
            default ->
                "";
        };
    }
}
