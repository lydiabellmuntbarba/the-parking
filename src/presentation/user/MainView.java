package presentation.user;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * Vista principal del dashboard d'usuari. Mostra la taula d'estat de les places,
 * les reserves actives, la seccio d'entrada/sortida de vehicles i els botons d'accio.
 */
public class MainView extends JFrame {

    private static final Color COLOR_HEADER  = new Color(17, 24, 39);
    private static final Color COLOR_FONS    = new Color(245, 245, 245);
    private static final Color COLOR_PRIMARI = new Color(99, 102, 241);
    private static final Color COLOR_VERD    = new Color(22, 163, 74);
    private static final Color COLOR_VERMELL = new Color(220, 38, 38);
    private static final Color COLOR_TARONJA = new Color(245, 158, 11);
    private static final Color COLOR_TEXT    = new Color(85, 85, 85);
    private static final Color COLOR_GRIS       = new Color(107, 114, 128);
    private static final Color COLOR_ROW_GREY   = new Color(229, 231, 235);

    private static final Color COLOR_MAGENTA    = new Color(171, 71, 188);
    private static final Color COLOR_LIGTH_GREY = new Color(238, 238, 238);

    private static final String[] COL_PLACES  = {"Space", "Floor", "Type", "Status", "Reservation", "Vehicle", "Actions"};
    private static final String[] COL_RESERVES = {"Space", "Floor", "Type", "License Plate", "Date"};
    private static final int COL_ACTIONS = 6;

    private JButton botoLogout;
    private JButton botoDeleteAccount;
    private JButton botoReservation;
    private JButton botoTraffic;
    private JButton botoChart;
    private java.awt.event.ActionListener enterParkingListener;

    private JLabel lblTotalVal;
    private JLabel lblOcupadesVal;
    private JLabel lblDisponiblesVal;
    private JLabel lblOccupancyRate;

    private DefaultTableModel modelPlaces;
    private JTable taulaPlaces;
    private DefaultTableModel modelReserves;
    private ExitView exitView;
    private JTable taulaReserves;
    private JButton botoCancelReserva;
    private JScrollPane mainScroll;
    private JPanel reservesPanel;
    private java.util.List<Integer> placeOwnerIds = new java.util.ArrayList<>();
    private int currentUserId = -1;

    /**
     * Crea el dashboard principal d'usuari amb totes les seccions: stats, taula de places, sortida i reserves.
     */
    public MainView() {
        super("Parking System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 800);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel fons = new JPanel(new BorderLayout());
        fons.setBackground(COLOR_FONS);
        fons.add(crearHeader(), BorderLayout.NORTH);
        fons.add(crearContingut(), BorderLayout.CENTER);
        setContentPane(fons);
    }

    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_HEADER);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));
        header.setPreferredSize(new Dimension(0, 65));

        JPanel panellTitol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panellTitol.setBackground(COLOR_HEADER);

        JLabel iconLabel = new JLabel("P");
        iconLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        iconLabel.setForeground(Color.WHITE);
        iconLabel.setOpaque(true);
        iconLabel.setBackground(COLOR_PRIMARI);
        iconLabel.setPreferredSize(new Dimension(36, 36));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel panellTexts = new JPanel();
        panellTexts.setLayout(new BoxLayout(panellTexts, BoxLayout.Y_AXIS));
        panellTexts.setBackground(COLOR_HEADER);

        JLabel lblTitol = new JLabel("Parking Dashboard");
        lblTitol.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTitol.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Real-time Parking Management");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSub.setForeground(new Color(156, 163, 175));

        panellTexts.add(lblTitol);
        panellTexts.add(lblSub);
        panellTitol.add(iconLabel);
        panellTitol.add(panellTexts);

        JPanel panellDreta = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        panellDreta.setBackground(COLOR_HEADER);

        botoDeleteAccount = new JButton("Delete Account");
        botoDeleteAccount.setFont(new Font("SansSerif", Font.PLAIN, 11));
        botoDeleteAccount.setForeground(new Color(156, 163, 175));
        botoDeleteAccount.setBackground(new Color(55, 65, 81));
        botoDeleteAccount.setOpaque(true);
        botoDeleteAccount.setBorderPainted(false);
        botoDeleteAccount.setFocusPainted(false);
        botoDeleteAccount.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        botoLogout = new JButton("Logout");
        botoLogout.setFont(new Font("SansSerif", Font.PLAIN, 13));
        botoLogout.setForeground(Color.WHITE);
        botoLogout.setBackground(new Color(55, 65, 81));
        botoLogout.setOpaque(true);
        botoLogout.setBorderPainted(false);
        botoLogout.setFocusPainted(false);
        botoLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        panellDreta.add(botoDeleteAccount);
        panellDreta.add(botoLogout);

        header.add(panellTitol, BorderLayout.WEST);
        header.add(panellDreta, BorderLayout.EAST);
        return header;
    }

    private JScrollPane crearContingut() {
        JPanel contingut = new JPanel();
        contingut.setLayout(new BoxLayout(contingut, BoxLayout.Y_AXIS));
        contingut.setBackground(COLOR_FONS);
        contingut.setBorder(new EmptyBorder(20, 20, 20, 20));

        contingut.add(crearFilaStats());
        contingut.add(Box.createRigidArea(new Dimension(0, 20)));
        contingut.add(crearFilaAccions());
        contingut.add(Box.createRigidArea(new Dimension(0, 20)));
        contingut.add(crearSeccioParkingStatus());
        contingut.add(Box.createRigidArea(new Dimension(0, 20)));
        contingut.add(creaSeccioExit());
        contingut.add(Box.createRigidArea(new Dimension(0, 20)));
        reservesPanel = crearSeccioReserves();
        contingut.add(reservesPanel);
        contingut.add(Box.createRigidArea(new Dimension(0, 20)));

        mainScroll = new JScrollPane(contingut);
        mainScroll.setBorder(BorderFactory.createEmptyBorder());
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        return mainScroll;
    }

    // --- SORTIDA VEHICLES ---
    private ExitView creaSeccioExit() {
        exitView = new ExitView();
        return exitView;
    }
    /**
     * @return la {@code ExitView} del panell de sortida de vehicles
     */
    public ExitView getExitView() {
        return exitView;
    }

    // --- STATS CARDS (4 targetes) ---
    private JPanel crearFilaStats() {
        JPanel fila = new JPanel(new GridLayout(1, 4, 14, 0));
        fila.setBackground(COLOR_FONS);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JPanel cardTotal = crearCardStat("Total Spaces", "0", COLOR_PRIMARI);
        lblTotalVal = (JLabel) ((JPanel) cardTotal.getComponent(1)).getComponent(0);

        JPanel cardOcupades = crearCardStat("Occupied", "0", COLOR_VERMELL);
        lblOcupadesVal = (JLabel) ((JPanel) cardOcupades.getComponent(1)).getComponent(0);

        JPanel cardDisponibles = crearCardStat("Available", "0", COLOR_VERD);
        lblDisponiblesVal = (JLabel) ((JPanel) cardDisponibles.getComponent(1)).getComponent(0);

        JPanel cardRate = crearCardStat("Occupancy Rate", "0%", COLOR_TARONJA);
        lblOccupancyRate = (JLabel) ((JPanel) cardRate.getComponent(1)).getComponent(0);

        fila.add(cardTotal);
        fila.add(cardOcupades);
        fila.add(cardDisponibles);
        fila.add(cardRate);
        return fila;
    }

    private JPanel crearCardStat(String titol, String valor, Color colorValor) {
        JPanel card = new JPanel(new BorderLayout(0, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel lblTitol = new JLabel(titol);
        lblTitol.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTitol.setForeground(COLOR_GRIS);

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

    private JPanel crearFilaAccions() {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        fila.setBackground(COLOR_FONS);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        botoReservation = new JButton("Make Reservation");
        botoReservation.setFont(new Font("SansSerif", Font.BOLD, 13));
        botoReservation.setBackground(COLOR_PRIMARI);
        botoReservation.setForeground(Color.WHITE);
        botoReservation.setOpaque(true);
        botoReservation.setBorderPainted(false);
        botoReservation.setFocusPainted(false);
        botoReservation.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botoReservation.setPreferredSize(new Dimension(180, 38));

        botoTraffic = new JButton("Start Traffic Simulation");
        botoTraffic.setFont(new Font("SansSerif", Font.BOLD, 13));
        botoTraffic.setBackground(new Color(5, 150, 105));
        botoTraffic.setForeground(Color.WHITE);
        botoTraffic.setOpaque(true);
        botoTraffic.setBorderPainted(false);
        botoTraffic.setFocusPainted(false);
        botoTraffic.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botoTraffic.setPreferredSize(new Dimension(210, 38));

        botoChart = new JButton("Occupancy Chart");
        botoChart.setFont(new Font("SansSerif", Font.BOLD, 13));
        botoChart.setBackground(new Color(55, 65, 81));
        botoChart.setForeground(Color.WHITE);
        botoChart.setOpaque(true);
        botoChart.setBorderPainted(false);
        botoChart.setFocusPainted(false);
        botoChart.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botoChart.setPreferredSize(new Dimension(170, 38));

        fila.add(botoReservation);
        fila.add(botoTraffic);
        fila.add(botoChart);
        return fila;
    }

    private JPanel crearSeccioParkingStatus() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(229, 231, 235), 1, true),
                new EmptyBorder(10, 10, 10, 10)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 420));

        JPanel headerSec = new JPanel(new BorderLayout());
        headerSec.setBackground(Color.WHITE);
        headerSec.setBorder(new EmptyBorder(10, 10, 20, 10));

        JPanel titolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        titolPanel.setBackground(Color.WHITE);

        JLabel iconBadge = new JLabel("📋");
        iconBadge.setFont(new Font("SansSerif", Font.PLAIN, 18));
        iconBadge.setOpaque(true);
        iconBadge.setBackground(new Color(236, 64, 122));
        iconBadge.setForeground(Color.WHITE);
        iconBadge.setPreferredSize(new Dimension(40, 40));
        iconBadge.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lblTitol = new JLabel("Parking Lot Status");
        lblTitol.setFont(new Font("SansSerif", Font.PLAIN, 18));
        lblTitol.setForeground(COLOR_TEXT);

        titolPanel.add(iconBadge);
        titolPanel.add(lblTitol);

        JPanel llegenda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        llegenda.setBackground(Color.WHITE);
        llegenda.add(crearPuntLlegenda("Available", COLOR_VERD));
        llegenda.add(crearPuntLlegenda("Occupied", COLOR_VERMELL));

        headerSec.add(titolPanel, BorderLayout.WEST);
        headerSec.add(llegenda, BorderLayout.EAST);

        modelPlaces = new DefaultTableModel(COL_PLACES, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        taulaPlaces = new JTable(modelPlaces);
        aplicarEstilModernTaula(taulaPlaces);

        taulaPlaces.getColumnModel().getColumn(0).setPreferredWidth(55);
        taulaPlaces.getColumnModel().getColumn(1).setPreferredWidth(50);
        taulaPlaces.getColumnModel().getColumn(2).setPreferredWidth(110);
        taulaPlaces.getColumnModel().getColumn(3).setPreferredWidth(90);
        taulaPlaces.getColumnModel().getColumn(4).setPreferredWidth(100);
        taulaPlaces.getColumnModel().getColumn(5).setPreferredWidth(110);
        taulaPlaces.getColumnModel().getColumn(6).setPreferredWidth(75);

        taulaPlaces.getColumnModel().getColumn(COL_ACTIONS).setCellRenderer(new ButtonCellRenderer());

        taulaPlaces.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int col = taulaPlaces.columnAtPoint(e.getPoint());
                int row = taulaPlaces.rowAtPoint(e.getPoint());
                if (col == COL_ACTIONS && row >= 0 && enterParkingListener != null) {
                    // mirem si el boto diu "Enter" o "Exit" per enviar la comanda correcta
                    Object cellValue = taulaPlaces.getValueAt(row, COL_ACTIONS);
                    if ("Occupied".equals(cellValue)) {
                        JOptionPane.showMessageDialog(MainView.this,
                                "This space is occupied or reserved by another user.",
                                "Space not available",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    String command = "Exit".equals(cellValue) ? "EXIT_PARKING:" + row : "ENTER_PARKING:" + row;
                    enterParkingListener.actionPerformed(
                            new java.awt.event.ActionEvent(this, 0, command)
                    );
                }
            }
        });

        JScrollPane scroll = new JScrollPane(taulaPlaces);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);

        card.add(headerSec, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel crearSeccioReserves() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(229, 231, 235), 1, true),
                new EmptyBorder(10, 10, 10, 10)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(10, 10, 20, 10));

        JPanel titolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        titolPanel.setBackground(Color.WHITE);

        JLabel iconBadge = new JLabel("🎟️");
        iconBadge.setFont(new Font("SansSerif", Font.PLAIN, 18));
        iconBadge.setOpaque(true);
        iconBadge.setBackground(new Color(171, 71, 188));
        iconBadge.setForeground(Color.WHITE);
        iconBadge.setPreferredSize(new Dimension(40, 40));
        iconBadge.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lblTitol = new JLabel("My Reservations");
        lblTitol.setFont(new Font("SansSerif", Font.PLAIN, 18));
        lblTitol.setForeground(COLOR_TEXT);

        titolPanel.add(iconBadge);
        titolPanel.add(lblTitol);

        botoCancelReserva = new JButton("Cancel Selected") {
            @Override protected void paintComponent(Graphics g) {
                setBackground(isEnabled() ? COLOR_VERMELL : new Color(245, 245, 245));
                setForeground(isEnabled() ? Color.WHITE   : new Color(150, 150, 150));
                super.paintComponent(g);
            }
        };
        botoCancelReserva.setFont(new Font("SansSerif", Font.PLAIN, 13));
        botoCancelReserva.setOpaque(true);
        botoCancelReserva.setBorderPainted(false);
        botoCancelReserva.setFocusPainted(false);
        botoCancelReserva.setBorder(new EmptyBorder(8, 18, 8, 18));
        botoCancelReserva.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botoCancelReserva.setEnabled(false);

        JPanel panelDreta = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panelDreta.setBackground(Color.WHITE);
        panelDreta.add(botoCancelReserva);

        header.add(titolPanel, BorderLayout.WEST);
        header.add(panelDreta, BorderLayout.EAST);

        modelReserves = new DefaultTableModel(COL_RESERVES, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        taulaReserves = new JTable(modelReserves);
        aplicarEstilModernTaula(taulaReserves);

        taulaReserves.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                botoCancelReserva.setEnabled(taulaReserves.getSelectedRow() >= 0);
            }
        });

        JScrollPane scroll = new JScrollPane(taulaReserves);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void aplicarEstilModernTaula(JTable taula) {
        taula.setFont(new Font("SansSerif", Font.PLAIN, 14));
        taula.setRowHeight(55);
        taula.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taula.setSelectionBackground(new Color(250, 245, 255));
        taula.setSelectionForeground(COLOR_TEXT);
        taula.getTableHeader().setReorderingAllowed(false);
        taula.setShowHorizontalLines(false);
        taula.setShowVerticalLines(false);
        taula.setIntercellSpacing(new Dimension(0, 0));

        taula.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel(val != null ? val.toString() : "");
                lbl.setFont(new Font("SansSerif", Font.PLAIN, 14));
                lbl.setForeground(COLOR_MAGENTA);
                lbl.setBackground(Color.WHITE);
                lbl.setOpaque(true);
                lbl.setBorder(new CompoundBorder(
                        new MatteBorder(0, 0, 1, 0, COLOR_LIGTH_GREY),
                        new EmptyBorder(15, 15, 15, 15)
                ));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                return lbl;
            }
        });
        taula.getTableHeader().setPreferredSize(new Dimension(0, 50));

        taula.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);

            boolean reserved = "Reserved".equalsIgnoreCase(String.valueOf(t.getValueAt(row, 4)));
            boolean available = "Free".equals(String.valueOf(t.getValueAt(row, 3)))
                || "Available".equals(String.valueOf(t.getValueAt(row, 3)));
            int ownerId = row >= 0 && row < placeOwnerIds.size() ? placeOwnerIds.get(row) : -1;
            boolean otherUserRow = (reserved || !available) && ownerId != -1 && ownerId != currentUserId;

            setBackground(sel ? new Color(250, 245, 255) : (otherUserRow ? COLOR_ROW_GREY : Color.WHITE));
                setForeground(COLOR_TEXT);
                setBorder(new CompoundBorder(
                        new MatteBorder(0, 0, 1, 0, COLOR_LIGTH_GREY),
                        new EmptyBorder(0, 15, 0, 15)
                ));

                if (val != null) {
                    String s = val.toString();
                    if (s.equalsIgnoreCase("CAR") || s.equalsIgnoreCase("Regular")) setText("🚗 Car");
                    else if (s.equalsIgnoreCase("MOTORCYCLE")) setText("🏍️ Motorcycle");
                    else if (s.equalsIgnoreCase("LARGE_VEHICLE") || s.equalsIgnoreCase("Large")) setText("🚐 Large Vehicle");
                    else if (s.equalsIgnoreCase("Free")) setText("🟢 Free");
                    else if (s.equalsIgnoreCase("Available")) setText("🟢 Available");
                    else if (s.equalsIgnoreCase("Occupied")) setText("🔴 Occupied");
                    else if (s.equalsIgnoreCase("Reserved")) setText("🟡 Reserved");
                    else setText(s);
                }

                return this;
            }
        });
    }

    private JPanel crearPuntLlegenda(String text, Color color) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        item.setBackground(Color.WHITE);
        JLabel dot = new JLabel("\u25CF");
        dot.setFont(new Font("SansSerif", Font.PLAIN, 10));
        dot.setForeground(color);
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(COLOR_TEXT);
        item.add(dot);
        item.add(lbl);
        return item;
    }

    private static class ButtonCellRenderer extends JButton implements TableCellRenderer {
        public ButtonCellRenderer() {
            setOpaque(true);
            setBorderPainted(false);
            setFocusPainted(false);
            setFont(new Font("SansSerif", Font.PLAIN, 12));
            setForeground(Color.WHITE);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            String text = value != null ? value.toString() : "";
            setText(text);

            JPanel wrapper = new JPanel(new GridBagLayout());
            wrapper.setBackground(isSelected ? new Color(250, 245, 255) : ("Occupied".equals(text) ? COLOR_ROW_GREY : Color.WHITE));
            wrapper.setBorder(new MatteBorder(0, 0, 1, 0, COLOR_LIGTH_GREY));

            if ("Enter".equals(text)) {
                setEnabled(true);
                setBackground(new Color(22, 163, 74));
                setForeground(Color.WHITE);
            } else if ("Exit".equals(text)) {
                setEnabled(true);
                setBackground(new Color(220, 38, 38));
                setForeground(Color.WHITE);
            } else {
                setEnabled(false);
                setBackground(new Color(156, 163, 175));
                setForeground(Color.WHITE);
            }
            setPreferredSize(new Dimension(70, 30));

            wrapper.add(this);
            return wrapper;
        }
    }

    /**
     * Carrega la llista de places a la taula sense id d'usuari actiu (totes les places es mostren iguals).
     * @param places llista de places a mostrar
     */
    public void carregarPlaces(List<Object[]> places) {
        carregarPlaces(places, -1);
    }

    /**
     * Carrega la llista de places a la taula. Diferencia visualment les places de l'usuari actiu
     * de les dels altres usuaris. Format: [numberSpot, floor, type, available, reserved, plate, ownerId].
     * @param places llista de places a mostrar
     * @param currentUserId id de l'usuari actiu per ressaltar les seves places
     */
    public void carregarPlaces(List<Object[]> places, int currentUserId) {
        this.currentUserId = currentUserId;
        modelPlaces.setRowCount(0);
        placeOwnerIds.clear();

        for (Object[] p : places) {
            String numero = String.valueOf(p[0]);
            String pis = String.valueOf(p[1]);
            String tipus = String.valueOf(p[2]);

            boolean disponible = Boolean.parseBoolean(String.valueOf(p[3]));
            boolean reservat = Boolean.parseBoolean(String.valueOf(p[4]));
            int ownerId = -1;
            if (p.length > 6 && p[6] != null) {
                try {
                    ownerId = Integer.parseInt(String.valueOf(p[6]));
                } catch (NumberFormatException ignored) {
                    ownerId = -1;
                }
            }
            placeOwnerIds.add(ownerId);

            String estatOcupacio;
            if (reservat && ownerId == currentUserId) {
                estatOcupacio = "Reserved";
            } else if (disponible) {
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

            // mostrem la matricula real si n'hi ha (ST11 ho demana explicitament)
            String matricula;
            if (p[5] != null) {
                matricula = p[5].toString();
            } else {
                matricula = "-";
            }

            // enter si la placa esta lliure, exit si el vehicle es de l'usuari actual,
            // i en qualsevol altre cas mostrem ocupat/no disponible
            String action;
            if ((reservat || !disponible) && ownerId != -1 && ownerId != currentUserId) {
                action = "Occupied";
            } else if (disponible) {
                action = "Enter";
            } else if (ownerId == currentUserId) {
                action = "Exit";
            } else {
                action = "Occupied";
            }

            modelPlaces.addRow(new Object[]{
                    numero,
                    pis,
                    tipus,
                    estatOcupacio,
                    estatReserva,
                    matricula,
                    action
            });
        }
    }

    private String formatTipus(String tipus) {
        if (tipus == null) return "-";
        switch (tipus) {
            case "CAR":            return "Car";
            case "MOTORCYCLE":     return "Motorcycle";
            case "LARGE_VEHICLE":  return "Large";
            default:               return tipus;
        }
    }

    /**
     * Actualitza les targetes d'estadistiques de dalt del dashboard.
     * @param total nombre total de places del parking
     * @param ocupades nombre de places ocupades
     * @param disponibles nombre de places disponibles
     */
    public void updateStats(int total, int ocupades, int disponibles) {
        lblTotalVal.setText(String.valueOf(total));
        lblOcupadesVal.setText(String.valueOf(ocupades));
        lblDisponiblesVal.setText(String.valueOf(disponibles));
        // calculem el percentatge d'ocupacio
        if (total > 0) {
            int perc = (int) ((double) ocupades / total * 100);
            lblOccupancyRate.setText(perc + "%");
        } else {
            lblOccupancyRate.setText("0%");
        }
    }

    /** @return el {@code JButton} de logout */
    public JButton getBotoLogout()           { return botoLogout; }
    /** @return el {@code JButton} d'eliminar compte */
    public JButton getBotoDeleteAccount()    { return botoDeleteAccount; }
    /** @return el {@code JButton} del grafic d'ocupacio */
    public JButton getBotoChart()            { return botoChart; }
    /**
     * Desplaça el scroll de la finestra fins a la seccio de reserves.
     */
    public void scrollToReserves() {
        SwingUtilities.invokeLater(() -> {
            java.awt.Rectangle bounds = reservesPanel.getBounds();
            mainScroll.getViewport().scrollRectToVisible(bounds);
        });
    }

    /** @return el {@code JButton} de fer una reserva */
    public JButton getBotoReservation()      { return botoReservation; }
    /** @return el {@code JButton} d'arrancar/aturar el simulador de transit */
    public JButton getBotoTraffic()          { return botoTraffic; }
    /** @return el {@code JButton} de cancelar la reserva seleccionada */
    public JButton getBotoCancelReserva()    { return botoCancelReserva; }

    /**
     * Retorna el tipus de vehicle de la placa a la fila indicada.
     * @param row index de la fila a la taula de places
     * @return tipus de vehicle (CAR, MOTORCYCLE o LARGE_VEHICLE), o null si la fila no existeix
     */
    public String getParkingTypeAtRow(int row) {
        if (row < 0 || row >= taulaPlaces.getRowCount()) return null;
        Object value = taulaPlaces.getValueAt(row, 2); // columna 2 = Type (despres de Floor)
        return value != null ? value.toString() : null;
    }

    /**
     * Retorna la matricula del vehicle a la fila indicada de la taula de places.
     * @param row index de la fila
     * @return matricula del vehicle, o null si la fila no existeix o la placa esta buida
     */
    public String getPlateAtRow(int row) {
        if (row < 0 || row >= taulaPlaces.getRowCount()) return null;
        Object value = taulaPlaces.getValueAt(row, 5);
        String plate = value != null ? value.toString() : "-";
        return plate.equals("-") ? null : plate;
    }

    /**
     * Carrega la llista de reserves de l'usuari a la taula de reserves.
     * @param reserves llista de reserves, cada {@code String[]} amb [placa, pis, tipus, matricula, data]
     */
    public void carregarReserves(java.util.List<String[]> reserves) {
        modelReserves.setRowCount(0);
        for (String[] fila : reserves) {
            modelReserves.addRow(fila);
        }
    }

    /**
     * @return codi de la placa de la reserva seleccionada, o null si no n'hi ha cap seleccionada
     */
    public String getSelectedReservationSpaceCode() {
        int row = taulaReserves.getSelectedRow();
        if (row < 0) return null;
        return String.valueOf(taulaReserves.getValueAt(row, 0));
    }

    /**
     * @return matricula del vehicle de la reserva seleccionada, o null si no n'hi ha cap seleccionada
     */
    public String getSelectedReservationPlate() {
        int row = taulaReserves.getSelectedRow();
        if (row < 0) return null;
        return String.valueOf(taulaReserves.getValueAt(row, 3));
    }

    /**
     * Registra el listener que gestionara les accions d'entrar i sortir vehicles de la taula de places.
     * @param enterParkingListener listener a assignar
     */
    public void setEnterParkingListener(java.awt.event.ActionListener enterParkingListener) {
        this.enterParkingListener = enterParkingListener;
    }

    /**
     * Mostra un dialeg d'error.
     * @param msg text de l'error a mostrar
     */
    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}