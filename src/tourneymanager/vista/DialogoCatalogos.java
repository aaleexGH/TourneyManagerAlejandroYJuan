/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import tourneymanager.datos.JuegoDAO;
import tourneymanager.datos.RolDAO;
import tourneymanager.modelo.Juego;
import tourneymanager.modelo.Rol;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

/**
 *
 * @author Alejandro y Juan
 */
public class DialogoCatalogos extends JDialog {

    private final JuegoDAO juegoDAO = new JuegoDAO();
    private final RolDAO rolDAO = new RolDAO();
    private JTable tablaJuegos;
    private JTable tablaRoles;
    private JuegosTableModel modeloJuegos;
    private RolesTableModel modeloRoles;

    public DialogoCatalogos(Frame parent) {
        super(parent, true);
        setTitle("Catálogos");
        initUI();
        cargarJuegos();
        cargarRoles();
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
        modeloRoles = new RolesTableModel(new ArrayList<>());
        tablaRoles = new JTable(modeloRoles);
        tablaRoles.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JButton btnAnyadirRol = new JButton("Añadir");
        JButton btnRenombrarRol = new JButton("Renombrar");
        JButton btnBorrarRol = new JButton("Borrar");
        btnAnyadirRol.addActionListener(evento -> anyadirRol());
        btnRenombrarRol.addActionListener(evento -> renombrarRol());
        btnBorrarRol.addActionListener(evento -> borrarRol());
        JPanel panelBotonesRoles = new JPanel(new FlowLayout());
        panelBotonesRoles.add(btnAnyadirRol);
        panelBotonesRoles.add(btnRenombrarRol);
        panelBotonesRoles.add(btnBorrarRol);
        JPanel panelRoles = new JPanel(new BorderLayout());
        panelRoles.add(new JScrollPane(tablaRoles), BorderLayout.CENTER);
        panelRoles.add(panelBotonesRoles, BorderLayout.SOUTH);
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Juegos", panelJuegos);
        pestanas.addTab("Roles", panelRoles);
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

    private void cargarRoles() {
        modeloRoles.setRoles(rolDAO.listar());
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

    private void anyadirRol() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre del nuevo rol:");
        if (nombre == null || nombre.trim().isEmpty()) {
            return;
        }
        if (rolDAO.insertar(new Rol(nombre.trim())) == -1) {
            mostrarError("Ya existe un rol con ese nombre.");
        }
        cargarRoles();
    }

    private void renombrarRol() {
        int fila = tablaRoles.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Rol rol = modeloRoles.getRol(fila);
        String nombre = JOptionPane.showInputDialog(this, "Nuevo nombre:", rol.getNombre());
        if (nombre == null || nombre.trim().isEmpty()) {
            return;
        }
        rol.setNombre(nombre.trim());
        if (!rolDAO.actualizar(rol)) {
            mostrarError("Ya existe un rol con ese nombre.");
        }
        cargarRoles();
    }

    private void borrarRol() {
        int fila = tablaRoles.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Rol rol = modeloRoles.getRol(fila);
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Borrar \"" + rol.getNombre() + "\"?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        if (!rolDAO.eliminar(rol.getId())) {
            mostrarError("No se puede borrar \"" + rol.getNombre() + "\": hay jugadores con ese rol.");
        }
        cargarRoles();
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
