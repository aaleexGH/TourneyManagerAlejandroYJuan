/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import tourneymanager.datos.JuegoDAO;
import tourneymanager.modelo.Juego;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

/**
 *
 * @author Alejandro y Juan
 */
public class DialogoCatalogos extends JDialog {

    private final JuegoDAO juegoDAO = new JuegoDAO();
    private JTable tablaJuegos;
    private JuegosTableModel modeloJuegos;

    public DialogoCatalogos(Frame parent) {
        super(parent, true);
        setTitle("Catálogos");
        initUI();
        cargarJuegos();
        setLocationRelativeTo(parent);
    }

    private void initUI() {
        modeloJuegos = new JuegosTableModel(new ArrayList<>());
        tablaJuegos = new JTable(modeloJuegos);
        tablaJuegos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JButton btnAnyadirJuego = new JButton("Añadir");
        JButton btnRenombrarJuego = new JButton("Renombrar");
        JButton btnBorrarJuego = new JButton("Borrar");
        btnAnyadirJuego.addActionListener(evento -> anyadirJuego());
        btnRenombrarJuego.addActionListener(evento -> renombrarJuego());
        btnBorrarJuego.addActionListener(evento -> borrarJuego());
        JPanel panelBotonesJuegos = new JPanel(new FlowLayout());
        panelBotonesJuegos.add(btnAnyadirJuego);
        panelBotonesJuegos.add(btnRenombrarJuego);
        panelBotonesJuegos.add(btnBorrarJuego);
        JPanel panelJuegos = new JPanel(new BorderLayout());
        panelJuegos.add(new JScrollPane(tablaJuegos), BorderLayout.CENTER);
        panelJuegos.add(panelBotonesJuegos, BorderLayout.SOUTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Juegos", panelJuegos);

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(evento -> dispose());
        JPanel panelCerrar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelCerrar.add(btnCerrar);

        add(pestanas, BorderLayout.CENTER);
        add(panelCerrar, BorderLayout.SOUTH);
        setSize(450, 380);
    }

    private void cargarJuegos() {
        modeloJuegos.setJuegos(juegoDAO.listar());
    }

    private void anyadirJuego() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre del nuevo juego:");
        if (nombre == null || nombre.trim().isEmpty()) {
            return;
        }
        if (juegoDAO.insertar(new Juego(nombre.trim())) == -1) {
            mostrarError("Ya existe un juego con ese nombre.");
        }
        cargarJuegos();
    }

    private void renombrarJuego() {
        int fila = tablaJuegos.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Juego juego = modeloJuegos.getJuego(fila);
        String nombre = JOptionPane.showInputDialog(this, "Nuevo nombre:", juego.getNombre());
        if (nombre == null || nombre.trim().isEmpty()) {
            return;
        }
        juego.setNombre(nombre.trim());
        if (!juegoDAO.actualizar(juego)) {
            mostrarError("Ya existe un juego con ese nombre.");
        }
        cargarJuegos();
    }

    private void borrarJuego() {
        int fila = tablaJuegos.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Juego juego = modeloJuegos.getJuego(fila);
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Borrar \"" + juego.getNombre() + "\"?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        if (!juegoDAO.eliminar(juego.getId())) {
            mostrarError("No se puede borrar \"" + juego.getNombre() + "\": hay torneos que lo usan.");
        }
        cargarJuegos();
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
