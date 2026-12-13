/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package tourneymanager.vista;

import tourneymanager.datos.EquipoDAO;
import tourneymanager.datos.EstadisticasDAO;
import tourneymanager.datos.InscripcionDAO;
import tourneymanager.datos.JuegoDAO;
import tourneymanager.datos.JugadorDAO;
import tourneymanager.datos.RolDAO;
import tourneymanager.datos.TorneoDAO;
import java.util.ArrayList;
import java.util.HashMap;
import tourneymanager.modelo.Equipo;
import tourneymanager.modelo.Juego;
import tourneymanager.modelo.Torneo;
import java.util.Map;
import tourneymanager.modelo.Inscripcion;
import javax.swing.JOptionPane;
import tourneymanager.modelo.Rol;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import tourneymanager.modelo.Jugador;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 *
 * @author aleja
 */
public class VentanaPrincipal extends javax.swing.JFrame {

    private final EquipoDAO equipoDAO = new EquipoDAO();
    private final TorneoDAO torneoDAO = new TorneoDAO();
    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();
    private final JugadorDAO jugadorDAO = new JugadorDAO();
    private final JuegoDAO juegoDAO = new JuegoDAO();
    private final RolDAO rolDAO = new RolDAO();
    private final EstadisticasDAO estadisticasDAO = new EstadisticasDAO();

    private EquiposTableModel modeloEquipos;
    private TorneosTableModel modeloTorneos;
    private InscripcionesTableModel modeloInscripciones;
    private JugadoresTableModel modeloJugadores;

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaPrincipal.class.getName());

    /**
     * Creates new form VentanaPrincipal
     */
    public VentanaPrincipal() {
        initComponents();
        configurarTablas();
        configurarMaestroDetalle();
        configurarBusqueda();
        cargarDatos();
        setLocationRelativeTo(null);
    }

    private void configurarTablas() {
        modeloEquipos = new EquiposTableModel(new ArrayList<>());
        tablaEquipos.setModel(modeloEquipos);
        modeloTorneos = new TorneosTableModel(new ArrayList<>(), new HashMap<>());
        tablaTorneos.setModel(modeloTorneos);
        modeloInscripciones = new InscripcionesTableModel(new ArrayList<>(), new HashMap<>(), new HashMap<>());
        tablaInscripciones.setModel(modeloInscripciones);
        modeloJugadores = new JugadoresTableModel(new ArrayList<>(), new HashMap<>());
        tablaJugadores.setModel(modeloJugadores);
    }

    private void cargarDatos() {
        cargarEquipos();
        cargarTorneos();
        modeloInscripciones.setInscripciones(inscripcionDAO.listar(), nombresEquipos(), nombresTorneos());
        actualizarEstadisticas();
    }

    private void cargarEquipos() {
        String texto = txtBuscarEquipo.getText().trim();
        if (texto.isEmpty()) {
            modeloEquipos.setEquipos(equipoDAO.listar());
        } else {
            modeloEquipos.setEquipos(equipoDAO.buscar(texto));
        }
        cargarJugadores();
    }

    private void cargarTorneos() {
        String texto = txtBuscarTorneo.getText().trim();
        if (texto.isEmpty()) {

            modeloTorneos.setTorneos(torneoDAO.listar(), nombresJuegos());
        } else {
            modeloTorneos.setTorneos(torneoDAO.buscar(texto), nombresJuegos());
        }
    }

    private Map<Integer, String> nombresJuegos() {
        Map<Integer, String> nombres = new HashMap<>();
        for (Juego juego : juegoDAO.listar()) {
            nombres.put(juego.getId(), juego.getNombre());
        }
        return nombres;
    }

    private Map<Integer, String> nombresEquipos() {
        Map<Integer, String> nombres = new HashMap<>();
        for (Equipo equipo : equipoDAO.listar()) {
            nombres.put(equipo.getId(), equipo.getNombre());
        }
        return nombres;
    }

    private Map<Integer, String> nombresTorneos() {
        Map<Integer, String> nombres = new HashMap<>();
        for (Torneo torneo : torneoDAO.listar()) {
            nombres.put(torneo.getId(), torneo.getNombre() + " (" + torneo.getFecha() + ")");
        }
        return nombres;
    }

    private Equipo equipoSeleccionado() {
        int fila = tablaEquipos.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        return modeloEquipos.getEquipo(fila);
    }

    private Torneo torneoSeleccionado() {
        int fila = tablaTorneos.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        return modeloTorneos.getTorneo(fila);
    }

    private Inscripcion inscripcionSeleccionada() {
        int fila = tablaInscripciones.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        return modeloInscripciones.getInscripcion(fila);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private boolean confirmar(String mensaje) {
        int respuesta = JOptionPane.showConfirmDialog(this, mensaje, "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return respuesta == JOptionPane.YES_OPTION;
    }

    private Map<Integer, String> nombresRoles() {
        Map<Integer, String> nombres = new HashMap<>();
        for (Rol rol : rolDAO.listar()) {
            nombres.put(rol.getId(), rol.getNombre());
        }
        return nombres;
    }

    private void configurarMaestroDetalle() {
        tablaEquipos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent evento) {
                cargarJugadores();
            }
        });
        tablaJugadores.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                if (evento.getClickCount() == 2) {
                    editarJugador();
                }
            }
        });
    }

    private void cargarJugadores() {
        Equipo equipo = equipoSeleccionado();
        if (equipo == null) {
            modeloJugadores.setJugadores(new ArrayList<>(), nombresRoles());
        } else {
            modeloJugadores.setJugadores(jugadorDAO.listarPorEquipo(equipo.getId()), nombresRoles());
        }
    }

    private void anyadirJugador() {
        Equipo equipo = equipoSeleccionado();
        if (equipo == null) {
            return;
        }
        DialogoJugador dialogo = new DialogoJugador(this, null);
        dialogo.setVisible(true);
        if (dialogo.isGuardado()) {
            Jugador jugador = dialogo.getJugador();
            jugador.setEquipoId(equipo.getId());
            if (jugadorDAO.insertar(jugador) == -1) {
                mostrarError("No se puede añadir: el equipo ya tiene 7 jugadores o ese nick ya existe.");
            }
            cargarJugadores();
        }
    }

    private void editarJugador() {
        int fila = tablaJugadores.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Jugador jugador = modeloJugadores.getJugador(fila);
        DialogoJugador dialogo = new DialogoJugador(this, jugador);
        dialogo.setVisible(true);
        if (dialogo.isGuardado()) {
            if (!jugadorDAO.actualizar(dialogo.getJugador())) {
                mostrarError("Ese nick ya existe.");
            }
            cargarJugadores();
        }
    }

    private void quitarJugador() {
        int fila = tablaJugadores.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Jugador jugador = modeloJugadores.getJugador(fila);
        if (confirmar("¿Quitar a \"" + jugador.getNick() + "\" del equipo?")) {
            jugadorDAO.eliminar(jugador.getId());
            cargarJugadores();
        }
    }

    private void configurarBusqueda() {
        txtBuscarEquipo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent evento) {
                cargarEquipos();
            }

            @Override
            public void removeUpdate(DocumentEvent evento) {
                cargarEquipos();
            }

            @Override
            public void changedUpdate(DocumentEvent evento) {
            }
        });
        txtBuscarTorneo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent evento) {
                cargarTorneos();
            }

            @Override
            public void removeUpdate(DocumentEvent evento) {
                cargarTorneos();
            }

            @Override
            public void changedUpdate(DocumentEvent evento) {
            }
        });
    }

    private void actualizarEstadisticas() {
        int equipos = equipoDAO.contar();
        int torneos = torneoDAO.contar();
        int inscripciones = inscripcionDAO.contar();
        double premios = estadisticasDAO.premioTotal();
        lblEquipos.setText("  Equipos: " + equipos);
        lblTorneos.setText("  |  Torneos: " + torneos);
        lblInscripciones.setText("  |  Inscripciones: " + inscripciones);
        lblPremios.setText("  |  Premios: " + String.format("%.2f €", premios));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabPrincipal = new javax.swing.JTabbedPane();
        panelEquipos = new javax.swing.JPanel();
        splitEquipos = new javax.swing.JSplitPane();
        scrollEquipos = new javax.swing.JScrollPane();
        tablaEquipos = new javax.swing.JTable();
        panelJugadores = new javax.swing.JPanel();
        scrollJugadores = new javax.swing.JScrollPane();
        tablaJugadores = new javax.swing.JTable();
        panelBotonesJugadores = new javax.swing.JPanel();
        btnAnyadirJugador = new javax.swing.JButton();
        btnEditarJugador = new javax.swing.JButton();
        btnQuitarJugador = new javax.swing.JButton();
        panelBuscarEquipos = new javax.swing.JPanel();
        lblBuscarEquipo = new javax.swing.JLabel();
        txtBuscarEquipo = new javax.swing.JTextField();
        panelTorneos = new javax.swing.JPanel();
        scrollTorneos = new javax.swing.JScrollPane();
        tablaTorneos = new javax.swing.JTable();
        panelBuscarTorneos = new javax.swing.JPanel();
        lblBuscarTorneo = new javax.swing.JLabel();
        txtBuscarTorneo = new javax.swing.JTextField();
        panelInscripciones = new javax.swing.JPanel();
        scrollInscripciones = new javax.swing.JScrollPane();
        tablaInscripciones = new javax.swing.JTable();
        panelEstadisticas = new javax.swing.JPanel();
        lblEquipos = new javax.swing.JLabel();
        lblTorneos = new javax.swing.JLabel();
        lblInscripciones = new javax.swing.JLabel();
        lblPremios = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("TourneyManager — Aragón eSports Club");
        setMinimumSize(new java.awt.Dimension(1000, 650));

        panelEquipos.setLayout(new java.awt.BorderLayout());

        splitEquipos.setDividerLocation(280);
        splitEquipos.setOrientation(javax.swing.JSplitPane.VERTICAL_SPLIT);
        splitEquipos.setResizeWeight(0.6);

        tablaEquipos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tablaEquipos.setRowHeight(26);
        tablaEquipos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollEquipos.setViewportView(tablaEquipos);

        splitEquipos.setLeftComponent(scrollEquipos);

        panelJugadores.setBorder(javax.swing.BorderFactory.createTitledBorder("Jugadores"));
        panelJugadores.setLayout(new java.awt.BorderLayout());

        tablaJugadores.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tablaJugadores.setRowHeight(26);
        tablaJugadores.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollJugadores.setViewportView(tablaJugadores);

        panelJugadores.add(scrollJugadores, java.awt.BorderLayout.CENTER);

        btnAnyadirJugador.setText("Editar");
        btnAnyadirJugador.addActionListener(this::btnAnyadirJugadorActionPerformed);
        panelBotonesJugadores.add(btnAnyadirJugador);

        btnEditarJugador.setText("Añadir");
        btnEditarJugador.addActionListener(this::btnEditarJugadorActionPerformed);
        panelBotonesJugadores.add(btnEditarJugador);

        btnQuitarJugador.setText("Quitar");
        btnQuitarJugador.addActionListener(this::btnQuitarJugadorActionPerformed);
        panelBotonesJugadores.add(btnQuitarJugador);

        panelJugadores.add(panelBotonesJugadores, java.awt.BorderLayout.SOUTH);

        splitEquipos.setRightComponent(panelJugadores);

        panelEquipos.add(splitEquipos, java.awt.BorderLayout.CENTER);

        panelBuscarEquipos.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblBuscarEquipo.setText("Buscar (nombre o ciudad):");
        panelBuscarEquipos.add(lblBuscarEquipo);

        txtBuscarEquipo.setColumns(25);
        panelBuscarEquipos.add(txtBuscarEquipo);

        panelEquipos.add(panelBuscarEquipos, java.awt.BorderLayout.NORTH);

        tabPrincipal.addTab("Equipos", panelEquipos);

        panelTorneos.setLayout(new java.awt.BorderLayout());

        tablaTorneos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tablaTorneos.setRowHeight(26);
        tablaTorneos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollTorneos.setViewportView(tablaTorneos);

        panelTorneos.add(scrollTorneos, java.awt.BorderLayout.CENTER);

        panelBuscarTorneos.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblBuscarTorneo.setText("Buscar (nombre):");
        panelBuscarTorneos.add(lblBuscarTorneo);

        txtBuscarTorneo.setColumns(25);
        panelBuscarTorneos.add(txtBuscarTorneo);

        panelTorneos.add(panelBuscarTorneos, java.awt.BorderLayout.NORTH);

        tabPrincipal.addTab("Torneos", panelTorneos);

        panelInscripciones.setLayout(new java.awt.BorderLayout());

        tablaInscripciones.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tablaInscripciones.setRowHeight(26);
        tablaInscripciones.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollInscripciones.setViewportView(tablaInscripciones);

        panelInscripciones.add(scrollInscripciones, java.awt.BorderLayout.CENTER);

        tabPrincipal.addTab("Inscripciones", panelInscripciones);

        getContentPane().add(tabPrincipal, java.awt.BorderLayout.CENTER);

        panelEstadisticas.setAlignmentX(0.0F);

        lblEquipos.setText("Equipos: 0");
        panelEstadisticas.add(lblEquipos);

        lblTorneos.setText("|  Torneos: 0");
        panelEstadisticas.add(lblTorneos);

        lblInscripciones.setText("|  Inscripciones: 0");
        panelEstadisticas.add(lblInscripciones);

        lblPremios.setText("|  Premios: 0 €");
        panelEstadisticas.add(lblPremios);

        getContentPane().add(panelEstadisticas, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAnyadirJugadorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnyadirJugadorActionPerformed
        anyadirJugador();
    }//GEN-LAST:event_btnAnyadirJugadorActionPerformed

    private void btnEditarJugadorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarJugadorActionPerformed
        editarJugador();
    }//GEN-LAST:event_btnEditarJugadorActionPerformed

    private void btnQuitarJugadorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarJugadorActionPerformed
        quitarJugador();
    }//GEN-LAST:event_btnQuitarJugadorActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnyadirJugador;
    private javax.swing.JButton btnEditarJugador;
    private javax.swing.JButton btnQuitarJugador;
    private javax.swing.JLabel lblBuscarEquipo;
    private javax.swing.JLabel lblBuscarTorneo;
    private javax.swing.JLabel lblEquipos;
    private javax.swing.JLabel lblInscripciones;
    private javax.swing.JLabel lblPremios;
    private javax.swing.JLabel lblTorneos;
    private javax.swing.JPanel panelBotonesJugadores;
    private javax.swing.JPanel panelBuscarEquipos;
    private javax.swing.JPanel panelBuscarTorneos;
    private javax.swing.JPanel panelEquipos;
    private javax.swing.JPanel panelEstadisticas;
    private javax.swing.JPanel panelInscripciones;
    private javax.swing.JPanel panelJugadores;
    private javax.swing.JPanel panelTorneos;
    private javax.swing.JScrollPane scrollEquipos;
    private javax.swing.JScrollPane scrollInscripciones;
    private javax.swing.JScrollPane scrollJugadores;
    private javax.swing.JScrollPane scrollTorneos;
    private javax.swing.JSplitPane splitEquipos;
    private javax.swing.JTabbedPane tabPrincipal;
    private javax.swing.JTable tablaEquipos;
    private javax.swing.JTable tablaInscripciones;
    private javax.swing.JTable tablaJugadores;
    private javax.swing.JTable tablaTorneos;
    private javax.swing.JTextField txtBuscarEquipo;
    private javax.swing.JTextField txtBuscarTorneo;
    // End of variables declaration//GEN-END:variables
}
