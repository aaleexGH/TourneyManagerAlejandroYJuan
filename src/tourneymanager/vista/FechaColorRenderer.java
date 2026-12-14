/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import java.awt.Color;
import java.awt.Component;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;

/**
 *
 * @author Alejandro y Juan
 */
public class FechaColorRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable tabla, Object valor, boolean seleccionada,
            boolean conFoco, int fila, int columna) {
        JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(
                tabla, valor, seleccionada, conFoco, fila, columna);

        if (!seleccionada) {
            Object textoFecha = tabla.getModel().getValueAt(fila, TorneosTableModel.COLUMNA_FECHA);
            LocalDate fecha = LocalDate.parse(textoFecha.toString());
            LocalDate hoy = LocalDate.now();

            Color fondo;
            if (fecha.isBefore(hoy)) {
                fondo = new Color(90, 90, 90);
            } else if (!fecha.isAfter(hoy.plusDays(7))) {
                fondo = new Color(175, 95, 15);
            } else {
                fondo = new Color(30, 115, 55);
            }
            etiqueta.setBackground(fondo);
            etiqueta.setForeground(Color.WHITE);
        }
        return etiqueta;
    }
}
