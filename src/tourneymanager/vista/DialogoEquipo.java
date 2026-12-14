/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import tourneymanager.modelo.Equipo;
import java.awt.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 *
 * @author Alejandro y Juan
 */
public class DialogoEquipo extends JDialog {

    private JTextField txtNombre;
    private JTextField txtCiudad;
    private JSpinner spnFundacion;
    private JButton btnLogo;
    private JLabel lblLogo;
    private JButton btnGuardar;
    private JButton btnCancelar;

    private Equipo equipo;
    private String rutaLogo;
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
        btnLogo = new JButton("Elegir logo");
        panelCampos.add(new JLabel("Logo:"));
        panelCampos.add(btnLogo);
        lblLogo = new JLabel("Sin logo", JLabel.CENTER);
        JScrollPane scrollLogo = new JScrollPane(lblLogo);
        scrollLogo.setPreferredSize(new Dimension(200, 160));

        btnGuardar = new JButton("Guardar");
        btnCancelar = new JButton("Cancelar");
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);
        btnLogo.addActionListener(evento -> elegirLogo());

        btnGuardar.addActionListener(evento -> guardar());
        btnCancelar.addActionListener(evento -> dispose());

        add(panelCampos, BorderLayout.CENTER);
        add(scrollLogo, BorderLayout.EAST);
        add(panelBotones, BorderLayout.SOUTH);
        pack();
    }

    private void elegirLogo() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Elegir logo del equipo");
        selector.setFileFilter(new FileNameExtensionFilter("Imágenes (png, jpg, gif)", "png", "jpg", "jpeg", "gif"));
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            mostrarLogo(selector.getSelectedFile().getAbsolutePath());
        }
    }

    private void mostrarLogo(String ruta) {
        rutaLogo = ruta;
        if (ruta == null) {
            lblLogo.setIcon(null);
            lblLogo.setText("Sin logo");
        } else {
            lblLogo.setIcon(new ImageIcon(ruta));
            lblLogo.setText("");
        }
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
        equipo.setLogo(rutaLogo);
        guardado = true;
        dispose();
    }

    private void rellenarCampos() {
        txtNombre.setText(equipo.getNombre());
        txtCiudad.setText(equipo.getCiudad());
        spnFundacion.setValue(equipo.getFundacion());
        mostrarLogo(equipo.getLogo());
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
