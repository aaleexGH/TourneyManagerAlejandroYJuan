/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import java.awt.Color;
import java.awt.Component;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;

/**
 *
 * @author Alejandro y Juan
 */
public class MedallaColorRenderer extends DefaultTableCellRenderer {

    private final int columnaPosicion;

    public MedallaColorRenderer(int columnaPosicion) {
        this.columnaPosicion = columnaPosicion;
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable tabla, Object valor, boolean seleccionada,
            boolean conFoco, int fila, int columna) {
        JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(
                tabla, valor, seleccionada, conFoco, fila, columna);

        if (!seleccionada) {
            Object posicion = tabla.getModel().getValueAt(fila, columnaPosicion);
            String texto = posicion != null ? posicion.toString() : "";

            Color fondo = switch (texto) {
                case "1" ->
                    new Color(212, 175, 55);
                case "2" ->
                    new Color(192, 192, 192);
                case "3" ->
                    new Color(205, 127, 50);
                default ->
                    null;
            };
            if (fondo != null) {
                etiqueta.setBackground(fondo);
                etiqueta.setForeground(Color.BLACK);
            } else {
                etiqueta.setBackground(tabla.getBackground());
                etiqueta.setForeground(tabla.getForeground());
            }
        }
        return etiqueta;
    }
}
