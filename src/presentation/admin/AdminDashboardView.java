package presentation.admin;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


/**
 * Vista del dashboard d'administrador. Mostra la taula de totes les places en temps real,
 * les estadistiques d'ocupació i els botons d'accio de l'admin.
 */
public class AdminDashboardView extends JPanel {

    // colors de l'app
    private static final Color COLOR_HEADER = new Color(17, 24, 39);
    private static final Color COLOR_FONS = new Color(243, 244, 246);
    private static final Color COLOR_VERD = new Color(22, 163, 74);
    private static final Color COLOR_VERMELL = new Color(220, 38, 38);
    private static final Color COLOR_PRIMARI = new Color(99, 102, 241);
    private static final Color COLOR_TEXT = new Color(17, 24, 39);
    private static final Color COLOR_GRIS = new Color(107, 114, 128);

    // columnes de la taula de places
    private static final String[] COLUMNES = {"Space Number", "Pis", "Type", "Status", "Reservation", "Vehicle Plate"};

    // components que necessita el controller
    private JButton botoLogout;
    private JButton botoAfegir;
    private JButton botoChart;

    // listener per doble click a una fila (per obrir el detall de la placa)
    private SpaceRowClickListener rowClickListener;

    /**
     * Listener per quan l'admin fa doble click a una fila de la taula de places.
     */
    public interface SpaceRowClickListener {
        /**
         * Es crida quan l'admin fa doble click a una fila. Obre el detall de la placa indicada.
         * @param numberSpot numero de la plaça seleccionada
         */
        void onSpaceClicked(int numberSpot);
    }

    /**
     * Registra el listener per al click de les files
     * @param listener Listener encarregat d'escoltar els clicks
     */
    public void registerRowClickListener(SpaceRowClickListener listener) {
        this.rowClickListener = listener;
    }

    // etiquetes d'estadistiques
    private JLabel lblTotalVal;
    private JLabel lblOcupadesVal;
    private JLabel lblDisponiblesVal;

    // taula de places
    private JTable taulaPlaces;
    private DefaultTableModel modelTaula;


    /**
     * Constructor de la View
     */
    public AdminDashboardView() {

        setLayout(new BorderLayout());
        setBackground(COLOR_FONS);

        add(crearHeader(), BorderLayout.NORTH);
        add(crearContingut(), BorderLayout.CENTER);
    }


    //  HEADER FOSC
    private JPanel crearHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_HEADER);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));
        header.setPreferredSize(new Dimension(0, 65));

        // titol a l'esquerra
        JPanel panellTitol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panellTitol.setBackground(COLOR_HEADER);

        JLabel iconLabel = new JLabel("P");
        iconLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        iconLabel.setForeground(Color.WHITE);
        iconLabel.setOpaque(true);
        iconLabel.setBackground(COLOR_PRIMARI);
        iconLabel.setPreferredSize(new Dimension(32, 32));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel panellTexts = new JPanel();
        panellTexts.setLayout(new BoxLayout(panellTexts, BoxLayout.Y_AXIS));
        panellTexts.setBackground(COLOR_HEADER);

        JLabel lblTitol = new JLabel("Admin Dashboard");
        lblTitol.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTitol.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Parking Space Management");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSub.setForeground(new Color(156, 163, 175));

        panellTexts.add(lblTitol);
        panellTexts.add(lblSub);

        panellTitol.add(iconLabel);
        panellTitol.add(panellTexts);

        // boto de logout a la dreta
        botoLogout = new JButton("Logout");
        botoLogout.setFont(new Font("SansSerif", Font.PLAIN, 12));
        botoLogout.setForeground(Color.WHITE);
        botoLogout.setBackground(new Color(55, 65, 81));
        botoLogout.setOpaque(true);
        botoLogout.setBorderPainted(false);
        botoLogout.setFocusPainted(false);
        botoLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        header.add(panellTitol, BorderLayout.WEST);
        header.add(botoLogout, BorderLayout.EAST);

        return header;
    }


    // CONTINGUT PRINCIPAL
    private JScrollPane crearContingut() {
        JPanel contingut = new JPanel();
        contingut.setLayout(new BoxLayout(contingut, BoxLayout.Y_AXIS));
        contingut.setBackground(COLOR_FONS);
        contingut.setBorder(new EmptyBorder(20, 20, 20, 20));

        // cards d'estadistiques
        contingut.add(crearFilaStats());
        contingut.add(Box.createRigidArea(new Dimension(0, 20)));

        // boto d'afegir plaça
        JPanel panellBotoAfegir = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panellBotoAfegir.setBackground(COLOR_FONS);
        panellBotoAfegir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        botoAfegir = new JButton("Manage Spaces");
        botoAfegir.setFont(new Font("SansSerif", Font.BOLD, 13));
        botoAfegir.setBackground(COLOR_PRIMARI);
        botoAfegir.setForeground(Color.WHITE);
        botoAfegir.setOpaque(true);
        botoAfegir.setBorderPainted(false);
        botoAfegir.setFocusPainted(false);
        botoAfegir.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botoAfegir.setPreferredSize(new Dimension(160, 38));
        panellBotoAfegir.add(botoAfegir);

        // boto per veure el grafic d'ocupacio
        botoChart = new JButton("Occupancy Chart");
        botoChart.setFont(new Font("SansSerif", Font.BOLD, 13));
        botoChart.setBackground(new Color(55, 65, 81));
        botoChart.setForeground(Color.WHITE);
        botoChart.setOpaque(true);
        botoChart.setBorderPainted(false);
        botoChart.setFocusPainted(false);
        botoChart.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botoChart.setPreferredSize(new Dimension(160, 38));
        panellBotoAfegir.add(Box.createRigidArea(new Dimension(12, 0)));
        panellBotoAfegir.add(botoChart);

        contingut.add(panellBotoAfegir);
        contingut.add(Box.createRigidArea(new Dimension(0, 20)));

        // card de la taula
        JPanel cardTaula = new JPanel(new BorderLayout(0, 12));
        cardTaula.setBackground(Color.WHITE);
        cardTaula.setBorder(new EmptyBorder(20, 20, 20, 20));
        cardTaula.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JLabel lblTaulaTitol = new JLabel("Parking Spaces");
        lblTaulaTitol.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTaulaTitol.setForeground(COLOR_TEXT);

        // taula de places
        modelTaula = new DefaultTableModel(COLUMNES, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        taulaPlaces = new JTable(modelTaula);
        taulaPlaces.setFont(new Font("SansSerif", Font.PLAIN, 13));
        taulaPlaces.setRowHeight(42);
        taulaPlaces.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taulaPlaces.getTableHeader().setFont(new Font("SansSerif", Font.PLAIN, 11));
        taulaPlaces.getTableHeader().setForeground(COLOR_GRIS);
        taulaPlaces.getTableHeader().setBackground(new Color(249, 250, 251));
        taulaPlaces.getTableHeader().setReorderingAllowed(false);
        taulaPlaces.setShowHorizontalLines(true);
        taulaPlaces.setGridColor(new Color(229, 231, 235));
        taulaPlaces.setIntercellSpacing(new Dimension(10, 1));

        // amplades de les columnes
        taulaPlaces.getColumnModel().getColumn(0).setPreferredWidth(100);
        taulaPlaces.getColumnModel().getColumn(1).setPreferredWidth(50);
        taulaPlaces.getColumnModel().getColumn(2).setPreferredWidth(100);
        taulaPlaces.getColumnModel().getColumn(3).setPreferredWidth(90);
        taulaPlaces.getColumnModel().getColumn(4).setPreferredWidth(100);
        taulaPlaces.getColumnModel().getColumn(5).setPreferredWidth(110);

        // doble click a una fila obre el detall de la placa (nomes admin)
        taulaPlaces.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && rowClickListener != null) {
                    int fila = taulaPlaces.rowAtPoint(e.getPoint());
                    if (fila >= 0) {
                        int numberSpot = (int) modelTaula.getValueAt(fila, 0);
                        rowClickListener.onSpaceClicked(numberSpot);
                    }
                }
            }
        });

        cardTaula.add(lblTaulaTitol, BorderLayout.NORTH);
        cardTaula.add(new JScrollPane(taulaPlaces), BorderLayout.CENTER);

        contingut.add(cardTaula);

        JScrollPane scroll = new JScrollPane(contingut);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }


    // fila de 3 targetes d'estadistiques (Total, Occupied, Available)
    private JPanel crearFilaStats() {
        JPanel fila = new JPanel(new GridLayout(1, 3, 14, 0));
        fila.setBackground(COLOR_FONS);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        // card total
        JPanel cardTotal = crearCardStat("Total Spaces", "0", COLOR_PRIMARI);
        lblTotalVal = (JLabel) ((JPanel) cardTotal.getComponent(1)).getComponent(0);

        // card ocupades (vermell)
        JPanel cardOcupades = crearCardStat("Occupied", "0", COLOR_VERMELL);
        lblOcupadesVal = (JLabel) ((JPanel) cardOcupades.getComponent(1)).getComponent(0);

        // card disponibles (verd)
        JPanel cardDisponibles = crearCardStat("Available", "0", COLOR_VERD);
        lblDisponiblesVal = (JLabel) ((JPanel) cardDisponibles.getComponent(1)).getComponent(0);

        fila.add(cardTotal);
        fila.add(cardOcupades);
        fila.add(cardDisponibles);

        return fila;
    }


    // crea una targeta d'estadistica individual
    private JPanel crearCardStat(String titol, String valor, Color colorValor) {
        JPanel card = new JPanel(new BorderLayout(0, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel lblTitol = new JLabel(titol);
        lblTitol.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTitol.setForeground(COLOR_GRIS);

        // usem un JPanel per guardar la ref al label del valor
        JPanel panellValor = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panellValor.setBackground(Color.WHITE);
        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblValor.setForeground(colorValor);
        panellValor.add(lblValor);

        card.add(lblTitol, BorderLayout.NORTH);
        card.add(panellValor, BorderLayout.CENTER);

        return card;
    }

    /**
     * Actualitza els numeros de les stats
     * @param total Numero total de places
     * @param ocupades Numero de places ocupades
     * @param disponibles Numero de places disponibles
     */
    public void updateStats(int total, int ocupades, int disponibles) {
        lblTotalVal.setText(String.valueOf(total));
        lblOcupadesVal.setText(String.valueOf(ocupades));
        lblDisponiblesVal.setText(String.valueOf(disponibles));
    }

    /**
     * Carrega la llista de places a la taula. Format: [numberSpot, floor, type, available, reserved, plate]
     * @param llistaPlaces llista de places a carregar
     */
    public void carregarPlaces(List<Object[]> llistaPlaces) {
        modelTaula.setRowCount(0);
        // bucle per recorrer i afegir cada fila
        for (Object[] dades : llistaPlaces) {

            int numero = (int) dades[0];
            int pis = (int) dades[1];
            String tipus = (String) dades[2];
            boolean lliure   = (boolean) dades[3];
            boolean reservat = (boolean) dades[4];

            String matricula;
            if (dades[5] != null) {
                matricula = (String) dades[5];
            } else {
                matricula = "-";
            }

            String estatOcupacio;
            if (lliure) {
                estatOcupacio = "Free";
            } else {
                estatOcupacio = "Occupied";
            }

            String estatReserva;
            if (reservat) {
                estatReserva = "Reserved";
            } else {
                estatReserva = "Available";
            }

            modelTaula.addRow(new Object[]{numero, pis, tipus, estatOcupacio, estatReserva, matricula});
        }
        taulaPlaces.clearSelection();
    }



    // getters dels botons per al controller

    /**
     * @return la instància {@code JButton} corresponent al botó de LOGOUT
     */
    public JButton getBotoLogout() { return botoLogout; }

    /**
     * @return la instància {@code JButton} corresponent al botó d'afegir places
     */
    public JButton getBotoAfegir() { return botoAfegir; }

    /**
     * @return la instància de {@code JButton} corresponent al botó de la Chart
     */
    public JButton getBotoChart() { return botoChart; }

}
