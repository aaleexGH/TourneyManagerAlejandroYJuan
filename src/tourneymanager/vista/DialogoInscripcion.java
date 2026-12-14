/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import tourneymanager.datos.EquipoDAO;
import tourneymanager.datos.TorneoDAO;
import tourneymanager.modelo.Equipo;
import tourneymanager.modelo.Inscripcion;
import tourneymanager.modelo.Torneo;
import java.awt.*;
import javax.swing.*;

/**
 *
 * @author Alejandro y Juan
 */
public class DialogoInscripcion extends JDialog {

    private JComboBox<Equipo> cmbEquipo;
    private JComboBox<Torneo> cmbTorneo;
    private JButton btnGuardar;
    private JButton btnCancelar;

    private Inscripcion inscripcion;
    private boolean guardado = false;

    public DialogoInscripcion(Frame parent, Inscripcion inscripcionAEditar) {
        super(parent, true);
        initUI();
        setLocationRelativeTo(parent);

        if (inscripcionAEditar != null) {
            this.inscripcion = inscripcionAEditar;
            setTitle("Editar inscripción");
        } else {
            this.inscripcion = new Inscripcion();
            setTitle("Inscribir equipo en torneo");
        }
    }

    private void initUI() {
        JPanel panelCampos = new JPanel(new GridLayout(4, 2, 8, 8));
        panelCampos.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));

        cmbEquipo = new JComboBox<>();
        for (Equipo equipo : new EquipoDAO().listar()) {
            cmbEquipo.addItem(equipo);
        }
        panelCampos.add(new JLabel("Equipo:"));
        panelCampos.add(cmbEquipo);

        cmbTorneo = new JComboBox<>();
        for (Torneo torneo : new TorneoDAO().listar()) {
            cmbTorneo.addItem(torneo);
        }
        panelCampos.add(new JLabel("Torneo:"));
        panelCampos.add(cmbTorneo);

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
        if (cmbEquipo.getSelectedItem() == null || cmbTorneo.getSelectedItem() == null) {
            mostrarError("Tiene que haber al menos un equipo y un torneo.");
            return;
        }
        Equipo equipo = (Equipo) cmbEquipo.getSelectedItem();
        Torneo torneo = (Torneo) cmbTorneo.getSelectedItem();

        inscripcion.setEquipoId(equipo.getId());
        inscripcion.setTorneoId(torneo.getId());
        guardado = true;
        dispose();
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public boolean isGuardado() {
        return guardado;
    }

    public Inscripcion getInscripcion() {
        return inscripcion;
    }
}
