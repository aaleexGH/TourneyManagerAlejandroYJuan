/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import tourneymanager.datos.JuegoDAO;
import tourneymanager.modelo.Juego;
import tourneymanager.modelo.Torneo;
import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import java.time.format.DateTimeParseException;

/**
 *
 * @author Alejandro y Juan
 */
public class DialogoTorneo extends JDialog {

    private JTextField txtNombre;
    private JComboBox<Juego> cmbJuego;
    private JTextField txtFecha;
    private JTextField txtPremio;
    private JCheckBox chkOnline;
    private JButton btnGuardar;
    private JButton btnCancelar;

    private Torneo torneo;
    private boolean guardado = false;

    public DialogoTorneo(Frame parent, Torneo torneoAEditar) {
        super(parent, true);
        initUI();
        setLocationRelativeTo(parent);

        if (torneoAEditar != null) {
            this.torneo = torneoAEditar;
            setTitle("Editar torneo");
            rellenarCampos();
        } else {
            this.torneo = new Torneo();
            setTitle("Añadir torneo");
        }
    }

    private void initUI() {
        JPanel panelCampos = new JPanel(new GridLayout(5, 2, 8, 8));
        panelCampos.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));

        txtNombre = new JTextField(20);
        panelCampos.add(new JLabel("Nombre:"));
        panelCampos.add(txtNombre);

        cmbJuego = new JComboBox<>();
        for (Juego juego : new JuegoDAO().listar()) {
            cmbJuego.addItem(juego);
        }
        panelCampos.add(new JLabel("Juego:"));
        panelCampos.add(cmbJuego);

        txtFecha = new JTextField(LocalDate.now().toString(), 10);
        panelCampos.add(new JLabel("Fecha (AAAA-MM-DD):"));
        panelCampos.add(txtFecha);

        txtPremio = new JTextField("0", 10);
        panelCampos.add(new JLabel("Premio (€):"));
        panelCampos.add(txtPremio);

        chkOnline = new JCheckBox("Se juega online");
        panelCampos.add(new JLabel("Online:"));
        panelCampos.add(chkOnline);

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
        String fecha = txtFecha.getText().trim();
        String textoPremio = txtPremio.getText().trim().replace(',', '.');
        if (nombre.isEmpty()) {
            mostrarError("El nombre no puede estar vacío.");
            return;
        }
        if (cmbJuego.getSelectedItem() == null) {
            mostrarError("No hay juegos: añade uno en Edición → Catálogos.");
            return;
        }
        if (!fechaValida(fecha)) {
            mostrarError("La fecha tiene que ser AAAA-MM-DD (por ejemplo, 2026-12-20).");
            return;
        }
        double premio;
        try {
            premio = Double.parseDouble(textoPremio);
        } catch (NumberFormatException error) {
            mostrarError("El premio tiene que ser un número.");
            return;
        } 
        if (premio < 0) {
            mostrarError("El premio no puede ser negativo.");
            return;
        }

        torneo.setNombre(nombre);
        torneo.setJuegoId(((Juego) cmbJuego.getSelectedItem()).getId());
        torneo.setFecha(fecha);
        torneo.setPremio(premio);
        torneo.setOnline(chkOnline.isSelected());
        guardado = true;
        dispose();
    }

    private boolean fechaValida(String texto) {
        try {
            LocalDate.parse(texto);
            return true;
        } catch (DateTimeParseException error) {
            return false;
        }
    }

    private void rellenarCampos() {
        txtNombre.setText(torneo.getNombre());
        txtFecha.setText(torneo.getFecha());
        txtPremio.setText(String.valueOf(torneo.getPremio()));
        chkOnline.setSelected(torneo.isOnline());
        for (int indice = 0; indice < cmbJuego.getItemCount(); indice++) {
            if (cmbJuego.getItemAt(indice).getId() == torneo.getJuegoId()) {
                cmbJuego.setSelectedIndex(indice);
            }
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public boolean isGuardado() {
        return guardado;
    }

    public Torneo getTorneo() {
        return torneo;
    }
}
