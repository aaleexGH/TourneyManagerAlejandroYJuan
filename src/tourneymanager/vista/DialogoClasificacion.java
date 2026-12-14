/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tourneymanager.vista;

import tourneymanager.datos.EquipoDAO;
import tourneymanager.datos.EstadisticasDAO;
import tourneymanager.datos.InscripcionDAO;
import tourneymanager.datos.TorneoDAO;
import tourneymanager.modelo.Equipo;
import tourneymanager.modelo.Inscripcion;
import tourneymanager.modelo.Torneo;
import java.awt.*;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Alejandro y Juan
 */
public class DialogoClasificacion extends JDialog {

    private JComboBox<Torneo> cmbTorneo;
    private DefaultTableModel modeloClasificacion;
    private DefaultTableModel modeloRanking;

    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();
    private final EquipoDAO equipoDAO = new EquipoDAO();
    private final EstadisticasDAO estadisticasDAO = new EstadisticasDAO();

    public DialogoClasificacion(Frame parent, int torneoInicial) {
        super(parent, true);
        setTitle("Clasificación y ranking");
        initUI(torneoInicial);
        cargarClasificacion();
        cargarRanking();
        setLocationRelativeTo(parent);
    }

    private void initUI(int torneoInicial) {
        cmbTorneo = new JComboBox<>();
        for (Torneo torneo : new TorneoDAO().listar()) {
            cmbTorneo.addItem(torneo);
            if (torneo.getId() == torneoInicial) {
                cmbTorneo.setSelectedItem(torneo);
            }
        }
        cmbTorneo.addActionListener(evento -> cargarClasificacion());

        modeloClasificacion = new DefaultTableModel(new Object[]{"Posición", "Equipo", "Puntos"}, 0);
        JTable tablaClasificacion = new JTable(modeloClasificacion);
        aplicarMedallas(tablaClasificacion);

        JPanel panelTorneo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTorneo.add(new JLabel("Torneo:"));
        panelTorneo.add(cmbTorneo);

        JPanel panelClasificacion = new JPanel(new BorderLayout());
        panelClasificacion.add(panelTorneo, BorderLayout.NORTH);
        panelClasificacion.add(new JScrollPane(tablaClasificacion), BorderLayout.CENTER);
        modeloRanking = new DefaultTableModel(new Object[]{"Puesto", "Equipo", "Puntos"}, 0);
        JTable tablaRanking = new JTable(modeloRanking);
        aplicarMedallas(tablaRanking);

        JPanel panelRanking = new JPanel(new BorderLayout());
        panelRanking.add(new JLabel("  Puntos: 1.º = 10 · 2.º = 6 · 3.º = 4 · resto con posición = 1"), BorderLayout.NORTH);
        panelRanking.add(new JScrollPane(tablaRanking), BorderLayout.CENTER);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Clasificación del torneo", panelClasificacion);
        pestanas.addTab("Ranking global", panelRanking);

        JButton btnCerrar = new JButton("Cerrar");
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(btnCerrar);
        btnCerrar.addActionListener(evento -> dispose());

        add(pestanas, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
        setSize(600, 450);
    }

    private void aplicarMedallas(JTable tabla) {
        MedallaColorRenderer renderer = new MedallaColorRenderer(0);
        for (int columna = 0; columna < tabla.getColumnCount(); columna++) {
            tabla.getColumnModel().getColumn(columna).setCellRenderer(renderer);
        }
    }

    private void cargarClasificacion() {
        modeloClasificacion.setRowCount(0);
        Torneo torneo = (Torneo) cmbTorneo.getSelectedItem();
        if (torneo == null) {
            return;
        }
        for (Inscripcion inscripcion : inscripcionDAO.listarPorTorneo(torneo.getId())) {
            Equipo equipo = equipoDAO.obtener(inscripcion.getEquipoId());
            if (inscripcion.getPosicion() == null) {
                modeloClasificacion.addRow(new Object[]{"Sin jugar", equipo.getNombre(), 0});
            } else {
                modeloClasificacion.addRow(new Object[]{inscripcion.getPosicion(), equipo.getNombre(), puntos(inscripcion.getPosicion())});
            }
        }
    }

    private void cargarRanking() {
        modeloRanking.setRowCount(0);
        Map<String, Integer> ranking = estadisticasDAO.ranking();
        int puesto = 1;
        for (String equipo : ranking.keySet()) {
            modeloRanking.addRow(new Object[]{puesto, equipo, ranking.get(equipo)});
            puesto++;
        }
    }

    private int puntos(int posicion) {
        return switch (posicion) {
            case 1 ->
                10;
            case 2 ->
                6;
            case 3 ->
                4;
            default ->
                1;
        };
    }
}
