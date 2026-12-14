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
import javax.swing.JTable;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableModel;
import java.io.IOException;
import java.io.PrintWriter;

/**
 *
 * @author Alejandro y Juan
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
        configurarPopup();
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
        FechaColorRenderer rendererFechas = new FechaColorRenderer();
        for (int columna = 0; columna < tablaTorneos.getColumnCount(); columna++) {
            tablaTorneos.getColumnModel().getColumn(columna).setCellRenderer(rendererFechas);
        }
        MedallaColorRenderer rendererMedallas = new MedallaColorRenderer(InscripcionesTableModel.COLUMNA_POSICION);
        for (int columna = 0; columna < tablaInscripciones.getColumnCount(); columna++) {
            tablaInscripciones.getColumnModel().getColumn(columna).setCellRenderer(rendererMedallas);
        }
        MouseAdapter dobleClic = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                if (evento.getClickCount() == 2) {
                    editarSeleccionado();
                }
            }
        };
        tablaEquipos.addMouseListener(dobleClic);
        tablaTorneos.addMouseListener(dobleClic);
        tablaInscripciones.addMouseListener(dobleClic);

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

    private void eliminarSeleccionado() {
        int pestana = tabPrincipal.getSelectedIndex();
        if (pestana == 0) {
            Equipo equipo = equipoSeleccionado();
            if (equipo == null) {
                return;
            }
            if (confirmar("¿Eliminar \"" + equipo.getNombre() + "\"?\nTambién se borrarán sus jugadores y sus inscripciones.")) {
                equipoDAO.eliminar(equipo.getId());
                cargarDatos();
            }
        } else if (pestana == 1) {
            Torneo torneo = torneoSeleccionado();
            if (torneo == null) {
                return;
            }
            if (confirmar("¿Eliminar \"" + torneo.getNombre() + "\"?\nTambién se borrarán sus inscripciones.")) {
                torneoDAO.eliminar(torneo.getId());
                cargarDatos();
            }
        } else {
            Inscripcion inscripcion = inscripcionSeleccionada();
            if (inscripcion == null) {
                return;
            }
            if (confirmar("¿Eliminar la inscripción seleccionada?")) {
                inscripcionDAO.eliminar(inscripcion.getId());
                cargarDatos();
            }
        }
    }

    private void configurarPopup() {
        tablaEquipos.setComponentPopupMenu(popupTabla);
        tablaTorneos.setComponentPopupMenu(popupTabla);
        tablaInscripciones.setComponentPopupMenu(popupTabla);
        MouseAdapter seleccionarFila = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent evento) {
                JTable tabla = (JTable) evento.getSource();
                int fila = tabla.rowAtPoint(evento.getPoint());
                if (fila >= 0) {
                    tabla.setRowSelectionInterval(fila, fila);
                }
            }
        };
        tablaEquipos.addMouseListener(seleccionarFila);
        tablaTorneos.addMouseListener(seleccionarFila);
        tablaInscripciones.addMouseListener(seleccionarFila);
    }

    private void exportarCSV() {
        int pestana = tabPrincipal.getSelectedIndex();
        if (pestana == 0) {
            exportar(modeloEquipos, "equipos");
        } else if (pestana == 1) {
            exportar(modeloTorneos, "torneos");
        } else {
            exportar(modeloInscripciones, "inscripciones");
        }
    }

    private void exportar(TableModel modelo, String nombre) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Exportar " + nombre + " a CSV");
        selector.setFileFilter(new FileNameExtensionFilter("Archivos CSV (*.csv)", "csv"));
        selector.setSelectedFile(new File(nombre + ".csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".csv")) {
            archivo = new File(archivo.getAbsolutePath() + ".csv");
        }
        try (PrintWriter escritor = new PrintWriter(archivo, "UTF-8")) {
            for (int columna = 0; columna < modelo.getColumnCount(); columna++) {
                if (columna > 0) {
                    escritor.print(";");
                }
                escritor.print(campo(modelo.getColumnName(columna)));
            }
            escritor.println();
            for (int fila = 0; fila < modelo.getRowCount(); fila++) {
                for (int columna = 0; columna < modelo.getColumnCount(); columna++) {
                    if (columna > 0) {
                        escritor.print(";");
                    }
                    escritor.print(campo(modelo.getValueAt(fila, columna)));
                }
                escritor.println();
            }
            JOptionPane.showMessageDialog(this, "Exportado a:\n" + archivo.getAbsolutePath());
        } catch (IOException error) {
            mostrarError("No se ha podido exportar el archivo.");
        }
    }

    private String campo(Object valor) {
        String texto = valor == null ? "" : valor.toString();
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }

    private void nuevo() {
        int pestana = tabPrincipal.getSelectedIndex();
        if (pestana == 0) {
            DialogoEquipo dialogo = new DialogoEquipo(this, null);
            dialogo.setVisible(true);
            if (dialogo.isGuardado()) {
                if (equipoDAO.insertar(dialogo.getEquipo()) == -1) {
                    mostrarError("Ya existe un equipo con ese nombre.");
                }
                cargarDatos();
            }
        } else if (pestana == 1) {
            DialogoTorneo dialogo = new DialogoTorneo(this, null);
            dialogo.setVisible(true);
            if (dialogo.isGuardado()) {
                if (torneoDAO.insertar(dialogo.getTorneo()) == -1) {
                    mostrarError("No se ha podido guardar el torneo.");
                }
                cargarDatos();
            }
        } else {
            DialogoInscripcion dialogo = new DialogoInscripcion(this, null);
            dialogo.setVisible(true);
            if (dialogo.isGuardado()) {
                if (inscripcionDAO.insertar(dialogo.getInscripcion()) == -1) {
                    mostrarError("No se puede inscribir: el torneo ya tiene 16 equipos, esa posición está ocupada o el equipo ya está inscrito.");
                }
                cargarDatos();
            }
        }
    }

    private void editarSeleccionado() {
        int pestana = tabPrincipal.getSelectedIndex();
        if (pestana == 0) {
            Equipo equipo = equipoSeleccionado();
            if (equipo == null) {
                return;
            }
            DialogoEquipo dialogo = new DialogoEquipo(this, equipo);
            dialogo.setVisible(true);
            if (dialogo.isGuardado()) {
                if (!equipoDAO.actualizar(dialogo.getEquipo())) {
                    mostrarError("Ya existe un equipo con ese nombre.");
                }
                cargarDatos();
            }
        } else if (pestana == 1) {
            Torneo torneo = torneoSeleccionado();
            if (torneo == null) {
                return;
            }
            DialogoTorneo dialogo = new DialogoTorneo(this, torneo);
            dialogo.setVisible(true);
            if (dialogo.isGuardado()) {
                if (!torneoDAO.actualizar(dialogo.getTorneo())) {
                    mostrarError("No se ha podido guardar el torneo.");
                }
                cargarDatos();
            }
        } else {
            Inscripcion inscripcion = inscripcionSeleccionada();
            if (inscripcion == null) {
                return;
            }
            DialogoInscripcion dialogo = new DialogoInscripcion(this, inscripcion);
            dialogo.setVisible(true);
            if (dialogo.isGuardado()) {
                if (!inscripcionDAO.actualizar(dialogo.getInscripcion())) {
                    mostrarError("No se puede guardar: esa posición está ocupada o el equipo ya está inscrito en ese torneo.");
                }
                cargarDatos();
            }
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        popupTabla = new javax.swing.JPopupMenu();
        popEditar = new javax.swing.JMenuItem();
        jSeparator4 = new javax.swing.JPopupMenu.Separator();
        popEliminar = new javax.swing.JMenuItem();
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
        jMenuBar1 = new javax.swing.JMenuBar();
        mnArchivo = new javax.swing.JMenu();
        mniExportar = new javax.swing.JMenuItem();
        jSeparator1 = new javax.swing.JPopupMenu.Separator();
        mniSalir = new javax.swing.JMenuItem();
        mnEdicion = new javax.swing.JMenu();
        mniNuevo = new javax.swing.JMenuItem();
        mniEditar = new javax.swing.JMenuItem();
        mniEliminar = new javax.swing.JMenuItem();
        jSeparator2 = new javax.swing.JPopupMenu.Separator();
        mniCatalogos = new javax.swing.JMenuItem();
        mnVer = new javax.swing.JMenu();
        mniTemaClaro = new javax.swing.JMenuItem();
        mniTemaOscuro = new javax.swing.JMenuItem();
        jSeparator3 = new javax.swing.JPopupMenu.Separator();
        mniClasificacion = new javax.swing.JMenuItem();
        mnAyuda = new javax.swing.JMenu();
        mniAcercaDe = new javax.swing.JMenuItem();

        popEditar.setText("Editar");
        popEditar.addActionListener(this::popEditarActionPerformed);
        popupTabla.add(popEditar);
        popupTabla.add(jSeparator4);

        popEliminar.setText("Eliminar");
        popEliminar.addActionListener(this::popEliminarActionPerformed);
        popupTabla.add(popEliminar);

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

        btnAnyadirJugador.setText("Añadir");
        btnAnyadirJugador.addActionListener(this::btnAnyadirJugadorActionPerformed);
        panelBotonesJugadores.add(btnAnyadirJugador);

        btnEditarJugador.setText("Editar");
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

        panelEstadisticas.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblEquipos.setText("Equipos: 0");
        panelEstadisticas.add(lblEquipos);

        lblTorneos.setText("|  Torneos: 0");
        panelEstadisticas.add(lblTorneos);

        lblInscripciones.setText("|  Inscripciones: 0");
        panelEstadisticas.add(lblInscripciones);

        lblPremios.setText("|  Premios: 0 €");
        panelEstadisticas.add(lblPremios);

        getContentPane().add(panelEstadisticas, java.awt.BorderLayout.SOUTH);

        mnArchivo.setText("Archivo");

        mniExportar.setText("Exportar CSV");
        mniExportar.addActionListener(this::mniExportarActionPerformed);
        mnArchivo.add(mniExportar);
        mnArchivo.add(jSeparator1);

        mniSalir.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_Q, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        mniSalir.setText("Salir");
        mniSalir.addActionListener(this::mniSalirActionPerformed);
        mnArchivo.add(mniSalir);

        jMenuBar1.add(mnArchivo);

        mnEdicion.setText("Edición");

        mniNuevo.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_N, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        mniNuevo.setText("Nuevo");
        mniNuevo.addActionListener(this::mniNuevoActionPerformed);
        mnEdicion.add(mniNuevo);

        mniEditar.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_E, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        mniEditar.setText("Editar");
        mniEditar.addActionListener(this::mniEditarActionPerformed);
        mnEdicion.add(mniEditar);

        mniEliminar.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_DELETE, 0));
        mniEliminar.setText("Eliminar");
        mniEliminar.addActionListener(this::mniEliminarActionPerformed);
        mnEdicion.add(mniEliminar);
        mnEdicion.add(jSeparator2);

        mniCatalogos.setText("Catálogos");
        mniCatalogos.addActionListener(this::mniCatalogosActionPerformed);
        mnEdicion.add(mniCatalogos);

        jMenuBar1.add(mnEdicion);

        mnVer.setText("Ver");

        mniTemaClaro.setText("Tema claro");
        mniTemaClaro.addActionListener(this::mniTemaClaroActionPerformed);
        mnVer.add(mniTemaClaro);

        mniTemaOscuro.setText("Tema oscuro");
        mniTemaOscuro.addActionListener(this::mniTemaOscuroActionPerformed);
        mnVer.add(mniTemaOscuro);
        mnVer.add(jSeparator3);

        mniClasificacion.setText("Clasificación y ranking");
        mniClasificacion.addActionListener(this::mniClasificacionActionPerformed);
        mnVer.add(mniClasificacion);

        jMenuBar1.add(mnVer);

        mnAyuda.setText("Ayuda");

        mniAcercaDe.setText("Acerca de");
        mniAcercaDe.addActionListener(this::mniAcercaDeActionPerformed);
        mnAyuda.add(mniAcercaDe);

        jMenuBar1.add(mnAyuda);

        setJMenuBar(jMenuBar1);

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

    private void mniExportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniExportarActionPerformed
        exportarCSV();
    }//GEN-LAST:event_mniExportarActionPerformed

    private void mniSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniSalirActionPerformed
        System.exit(0);
    }//GEN-LAST:event_mniSalirActionPerformed

    private void mniNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniNuevoActionPerformed
        nuevo();
    }//GEN-LAST:event_mniNuevoActionPerformed

    private void mniEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniEditarActionPerformed
        editarSeleccionado();
    }//GEN-LAST:event_mniEditarActionPerformed

    private void mniEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniEliminarActionPerformed
        eliminarSeleccionado();
    }//GEN-LAST:event_mniEliminarActionPerformed

    private void mniCatalogosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniCatalogosActionPerformed
        DialogoCatalogos dialogo = new DialogoCatalogos(this);
        dialogo.setVisible(true);
        cargarDatos();
    }//GEN-LAST:event_mniCatalogosActionPerformed

    private void mniTemaClaroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniTemaClaroActionPerformed
        JOptionPane.showMessageDialog(this,
                "El tema se aplica al arrancar, antes de crear la ventana (Main).\n"
                + "Esta versión usa el tema oscuro de FlatLaf.",
                "Tema", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_mniTemaClaroActionPerformed

    private void mniTemaOscuroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniTemaOscuroActionPerformed
        JOptionPane.showMessageDialog(this,
                "La aplicación ya usa el tema oscuro de FlatLaf.",
                "Tema", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_mniTemaOscuroActionPerformed

    private void mniClasificacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniClasificacionActionPerformed
        Torneo torneo = torneoSeleccionado();
        int torneoId = (torneo == null) ? 0 : torneo.getId();
        new DialogoClasificacion(this, torneoId).setVisible(true);

    }//GEN-LAST:event_mniClasificacionActionPerformed

    private void mniAcercaDeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniAcercaDeActionPerformed
        JOptionPane.showMessageDialog(this,
                "TourneyManager 1.0\n"
                + "Gestor de torneos de eSports del Aragón eSports Club\n\n"
                + "Autores: Juan y Alejandro\n"
                + "2.º DAM · Desarrollo de Interfaces · Izquierdo FP",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_mniAcercaDeActionPerformed

    private void popEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_popEditarActionPerformed
        editarSeleccionado();
    }//GEN-LAST:event_popEditarActionPerformed

    private void popEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_popEliminarActionPerformed
        eliminarSeleccionado();
    }//GEN-LAST:event_popEliminarActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnyadirJugador;
    private javax.swing.JButton btnEditarJugador;
    private javax.swing.JButton btnQuitarJugador;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPopupMenu.Separator jSeparator1;
    private javax.swing.JPopupMenu.Separator jSeparator2;
    private javax.swing.JPopupMenu.Separator jSeparator3;
    private javax.swing.JPopupMenu.Separator jSeparator4;
    private javax.swing.JLabel lblBuscarEquipo;
    private javax.swing.JLabel lblBuscarTorneo;
    private javax.swing.JLabel lblEquipos;
    private javax.swing.JLabel lblInscripciones;
    private javax.swing.JLabel lblPremios;
    private javax.swing.JLabel lblTorneos;
    private javax.swing.JMenu mnArchivo;
    private javax.swing.JMenu mnAyuda;
    private javax.swing.JMenu mnEdicion;
    private javax.swing.JMenu mnVer;
    private javax.swing.JMenuItem mniAcercaDe;
    private javax.swing.JMenuItem mniCatalogos;
    private javax.swing.JMenuItem mniClasificacion;
    private javax.swing.JMenuItem mniEditar;
    private javax.swing.JMenuItem mniEliminar;
    private javax.swing.JMenuItem mniExportar;
    private javax.swing.JMenuItem mniNuevo;
    private javax.swing.JMenuItem mniSalir;
    private javax.swing.JMenuItem mniTemaClaro;
    private javax.swing.JMenuItem mniTemaOscuro;
    private javax.swing.JPanel panelBotonesJugadores;
    private javax.swing.JPanel panelBuscarEquipos;
    private javax.swing.JPanel panelBuscarTorneos;
    private javax.swing.JPanel panelEquipos;
    private javax.swing.JPanel panelEstadisticas;
    private javax.swing.JPanel panelInscripciones;
    private javax.swing.JPanel panelJugadores;
    private javax.swing.JPanel panelTorneos;
    private javax.swing.JMenuItem popEditar;
    private javax.swing.JMenuItem popEliminar;
    private javax.swing.JPopupMenu popupTabla;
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
