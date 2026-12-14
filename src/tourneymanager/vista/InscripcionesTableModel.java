/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import tourneymanager.modelo.Inscripcion;
import java.util.List;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author Alejandro y Juan
 */
public class InscripcionesTableModel extends AbstractTableModel {

    public static final int COLUMNA_POSICION = 2;

    private static final String[] COLUMNAS = {"Equipo", "Torneo", "Posición"};

    private List<Inscripcion> inscripciones;
    private Map<Integer, String> equipos;
    private Map<Integer, String> torneos;

    public InscripcionesTableModel(List<Inscripcion> inscripciones, Map<Integer, String> equipos, Map<Integer, String> torneos) {
        this.inscripciones = inscripciones;
        this.equipos = equipos;
        this.torneos = torneos;
    }

    public void setInscripciones(List<Inscripcion> inscripciones, Map<Integer, String> equipos, Map<Integer, String> torneos) {
        this.inscripciones = inscripciones;
        this.equipos = equipos;
        this.torneos = torneos;
        fireTableDataChanged();
    }

    public Inscripcion getInscripcion(int fila) {
        return inscripciones.get(fila);
    }

    @Override
    public int getRowCount() {
        return inscripciones.size();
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
        Inscripcion inscripcion = inscripciones.get(fila);
        return switch (columna) {
            case 0 ->
                equipos.get(inscripcion.getEquipoId());
            case 1 ->
                torneos.get(inscripcion.getTorneoId());
            case 2 ->
                inscripcion.getPosicion() == null ? "Sin jugar" : inscripcion.getPosicion();
            default ->
                "";
        };
    }
}
