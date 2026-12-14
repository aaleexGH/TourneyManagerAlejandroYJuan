/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import tourneymanager.modelo.Equipo;
import java.awt.*;
import javax.swing.*;

/**
 *
 * @author Alejandro y Juan
 */
public class DialogoEquipo extends JDialog {

    private JTextField txtNombre;
    private JTextField txtCiudad;
    private JSpinner spnFundacion;
    private JButton btnGuardar;
    private JButton btnCancelar;

    private Equipo equipo;
    private boolean guardado = false;

    public DialogoEquipo(Frame parent, Equipo equipoAEditar) {
        super(parent, true);
        initUI();
        setLocationRelativeTo(parent);

        if (equipoAEditar != null) {
            this.equipo = equipoAEditar;
            setTitle("Editar equipo");
            rellenarCampos();

        } else {
            this.equipo = new Equipo();
            setTitle("Añadir equipo");
        }
    }

    private void initUI() {
        JPanel panelCampos = new JPanel(new GridLayout(4, 2, 8, 8));
        panelCampos.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));

        txtNombre = new JTextField(20);
        panelCampos.add(new JLabel("Nombre:"));
        panelCampos.add(txtNombre);

        txtCiudad = new JTextField(20);
        panelCampos.add(new JLabel("Ciudad:"));
        panelCampos.add(txtCiudad);

        spnFundacion = new JSpinner(new SpinnerNumberModel(2020, 1990, 2100, 1));
        panelCampos.add(new JLabel("Fundación:"));
        panelCampos.add(spnFundacion);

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
        String nombre = txtNombre.getText().trim();
        String ciudad = txtCiudad.getText().trim();
        if (nombre.isEmpty()) {
            mostrarError("El nombre no puede estar vacío.");
            return;
        }
        if (ciudad.isEmpty()) {
            mostrarError("La ciudad no puede estar vacía.");
            return;
        }

        equipo.setNombre(nombre);
        equipo.setCiudad(ciudad);
        equipo.setFundacion((Integer) spnFundacion.getValue());
        guardado = true;
        dispose();
    }

    private void rellenarCampos() {
        txtNombre.setText(equipo.getNombre());
        txtCiudad.setText(equipo.getCiudad());
        spnFundacion.setValue(equipo.getFundacion());
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public boolean isGuardado() {
        return guardado;
    }

    public Equipo getEquipo() {
        return equipo;
    }
}
