/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import tourneymanager.datos.RolDAO;
import tourneymanager.modelo.Jugador;
import tourneymanager.modelo.Rol;
import java.awt.*;
import javax.swing.*;

/**
 *
 * @author Alejandro y Juan
 */
public class DialogoJugador extends JDialog {

    private JTextField txtNick;
    private JTextField txtNombre;
    private JSpinner spnEdad;
    private JComboBox<Rol> cmbRol;
    private JButton btnGuardar;
    private JButton btnCancelar;

    private Jugador jugador;
    private boolean guardado = false;

    public DialogoJugador(Frame parent, Jugador jugadorAEditar) {
        super(parent, true);
        initUI();
        setLocationRelativeTo(parent);

        if (jugadorAEditar != null) {
            this.jugador = jugadorAEditar;
            setTitle("Editar jugador");
            rellenarCampos();
        } else {
            this.jugador = new Jugador();
            setTitle("Añadir jugador");
        }
    }

    private void initUI() {
        JPanel panelCampos = new JPanel(new GridLayout(4, 2, 8, 8));
        panelCampos.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));

        txtNick = new JTextField(15);
        panelCampos.add(new JLabel("Nick:"));
        panelCampos.add(txtNick);

        txtNombre = new JTextField(20);
        panelCampos.add(new JLabel("Nombre:"));
        panelCampos.add(txtNombre);

        spnEdad = new JSpinner(new SpinnerNumberModel(18, 14, 60, 1));
        panelCampos.add(new JLabel("Edad:"));
        panelCampos.add(spnEdad);

        cmbRol = new JComboBox<>();
        for (Rol rol : new RolDAO().listar()) {
            cmbRol.addItem(rol);
        }
        panelCampos.add(new JLabel("Rol:"));
        panelCampos.add(cmbRol);

        btnGuardar = new JButton("Guardar");
        btnCancelar = new JButton("Cancelar");
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);

        btnGuardar.addActionListener(evento -> guardar());
        btnCancelar.addActionListener(evento -> dispose());

        add(panelCampos, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
        pack();
    }

    private void guardar() {
        String nick = txtNick.getText().trim();
        String nombre = txtNombre.getText().trim();

        if (nick.isEmpty()) {
            mostrarError("El nick no puede estar vacío.");
            return;
        }
        if (nombre.isEmpty()) {
            mostrarError("El nombre no puede estar vacío.");
            return;
        }
        if (cmbRol.getSelectedItem() == null) {
            mostrarError("No hay roles: añade uno en Edición → Catálogos.");
            return;
        }

        jugador.setNick(nick);
        jugador.setNombre(nombre);
        jugador.setEdad((Integer) spnEdad.getValue());
        jugador.setRolId(((Rol) cmbRol.getSelectedItem()).getId());
        guardado = true;
        dispose();
    }

    private void rellenarCampos() {
        txtNick.setText(jugador.getNick());
        txtNombre.setText(jugador.getNombre());
        spnEdad.setValue(jugador.getEdad());
        for (int indice = 0; indice < cmbRol.getItemCount(); indice++) {
            if (cmbRol.getItemAt(indice).getId() == jugador.getRolId()) {
                cmbRol.setSelectedIndex(indice);
            }
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public boolean isGuardado() {
        return guardado;
    }

    public Jugador getJugador() {
        return jugador;
    }
}