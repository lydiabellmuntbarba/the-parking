package presentation.user;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Vista del wizard de reserva de places. Guia l'usuari pels 3 passos:
 * 1) introduir matricula i tipus de vehicle, 2) seleccionar plaça disponible, 3) confirmar reserva.
 */
public class ReservationView extends JPanel {

    private static final Color C_PRIMARY    = new Color(0x5B5FEF);
    private static final Color C_PRIMARY_DK = new Color(0x4A4FD8);
    private static final Color C_BG         = new Color(0xF0F2FF);
    private static final Color C_SURFACE    = Color.WHITE;
    private static final Color C_TEXT       = new Color(0x1E293B);
    private static final Color C_MUTED      = new Color(0x64748B);
    private static final Color C_BORDER     = new Color(0xE2E8F0);
    private static final Color C_SUCCESS    = new Color(0x22C55E);
    private static final Color C_ERROR      = new Color(0xEF4444);
    private static final Color C_ROW_ALT    = new Color(0xF8F9FF);
    private static final Color C_SEL_BG     = new Color(0xEEEFFC);



    private static final Font FONT_TITLE  = new Font("SansSerif", Font.BOLD,  20);
    private static final Font FONT_SECT   = new Font("SansSerif", Font.BOLD,  15);
    private static final Font FONT_LABEL  = new Font("SansSerif", Font.BOLD,  13);
    private static final Font FONT_BODY   = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_SMALL  = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_BTN    = new Font("SansSerif", Font.BOLD,  13);

    private static final String CARD_FORM    = "FORM";
    private static final String CARD_SPACES  = "SPACES";
    private static final String CARD_CONFIRM = "CONFIRM";

    private static final String PH_PLATE = "e.g. 1234";

    private IReservationController controller;

    private String currentLicensePlate;
    private String currentVehicleType;
    private String selectedSpaceCode;
    private String selectedSpaceFloor;

    private CardLayout cardLayout;
    private JPanel     cardPanel;

    private final JLabel[] stepPills = new JLabel[3];

    private JTextField     tfPlate;
    private JComboBox<String> cbType;
    private JLabel         lblErrForm;

    private DefaultTableModel spacesModel;
    private JTable            tblSpaces;
    private JLabel            lblSpacesInfo;
    private JLabel            lblErrSpaces;
    private JButton           btnReserve;

    private JLabel lblResSpace;
    private JLabel lblResFloor;
    private JLabel lblResPlate;
    private JLabel lblResType;


    /**
     * Crea el wizard de reserva amb els 3 passos: dades vehicle, seleccio de placa i confirmacio.
     */
    public ReservationView() {
        setLayout(new BorderLayout());
        setBackground(C_BG);
        setBorder(new EmptyBorder(28, 36, 28, 36));
        buildUI();
    }

    /**
     * Assigna el controller que gestionara les operacions de reserves d'aquesta vista.
     * @param controller controller de reserves a assignar
     */
    public void setController(IReservationController controller) {
        this.controller = controller;
    }


    private void buildUI() {
        add(buildPageHeader(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);
        cardPanel.setBackground(C_BG);
        cardPanel.add(buildStep1(), CARD_FORM);
        cardPanel.add(buildStep2(), CARD_SPACES);
        cardPanel.add(buildStep3(), CARD_CONFIRM);

        add(cardPanel, BorderLayout.CENTER);
        activateStep(0, CARD_FORM);
    }


    private JPanel buildPageHeader() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(0, 0, 22, 0));

        JLabel title = new JLabel("Make a Reservation");
        title.setFont(FONT_TITLE);
        title.setForeground(C_TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Reserve your parking space in 3 easy steps");
        sub.setFont(FONT_BODY);
        sub.setForeground(C_MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        p.add(title);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        p.add(Box.createVerticalStrut(18));
        p.add(buildStepBar());
        return p;
    }

    private JPanel buildStepBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bar.setBackground(C_BG);

        String[] labels = {"1  Vehicle Info", "2  Choose Space", "3  Confirmed"};
        for (int i = 0; i < 3; i++) {
            stepPills[i] = new JLabel("  " + labels[i] + "  ");
            stepPills[i].setFont(FONT_SMALL);
            stepPills[i].setOpaque(true);
            bar.add(stepPills[i]);
            if (i < 2) {
                JLabel arrow = new JLabel("   ›   ");
                arrow.setFont(FONT_BODY);
                arrow.setForeground(C_MUTED);
                bar.add(arrow);
            }
        }
        return bar;
    }

    private void activateStep(int step, String card) {
        cardLayout.show(cardPanel, card);
        for (int i = 0; i < stepPills.length; i++) {
            JLabel pill = stepPills[i];
            if (i == step) {
                pill.setBackground(C_PRIMARY);
                pill.setForeground(Color.WHITE);
                pill.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(C_PRIMARY, 1, true),
                        new EmptyBorder(5, 14, 5, 14)));
            } else if (i < step) {
                pill.setBackground(new Color(0xDEE0FD));
                pill.setForeground(C_PRIMARY);
                pill.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(C_PRIMARY, 1, true),
                        new EmptyBorder(5, 14, 5, 14)));
            } else {
                pill.setBackground(C_SURFACE);
                pill.setForeground(C_MUTED);
                pill.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(C_BORDER, 1, true),
                        new EmptyBorder(5, 14, 5, 14)));
            }
        }
    }


    private JPanel buildStep1() {
        JPanel outer = centeredOuter();

        JPanel card = surfaceCard(480);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.add(sectionTitle("Vehicle Information"));
        card.add(Box.createVerticalStrut(20));

        // License plate
        card.add(fieldLabel("License Plate *"));
        card.add(Box.createVerticalStrut(6));
        tfPlate = styledTextField(PH_PLATE);
        card.add(tfPlate);
        card.add(Box.createVerticalStrut(16));

        // Vehicle type
        card.add(fieldLabel("Vehicle Type *"));
        card.add(Box.createVerticalStrut(6));
        cbType = new JComboBox<>(new String[]{"Select vehicle type…", "Motorcycle", "Car", "Large Car"});
        cbType.setFont(FONT_BODY);
        cbType.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        cbType.setBackground(C_SURFACE);
        card.add(cbType);
        card.add(Box.createVerticalStrut(14));

        lblErrForm = errorLabel();
        card.add(lblErrForm);
        card.add(Box.createVerticalStrut(22));

        JButton btnSearch = primaryButton("Search Available Spaces  →");
        btnSearch.setAlignmentX(CENTER_ALIGNMENT);
        btnSearch.addActionListener(e -> onSearchClicked());
        card.add(btnSearch);

        outer.add(card);
        return outer;
    }

    private void onSearchClicked() {
        lblErrForm.setText(" ");

        String plate = plateText();
        String type  = (String) cbType.getSelectedItem();

        if (plate.isEmpty()) {
            setError(lblErrForm, "Please enter the license plate.");
            return;
        }
        if (!plate.matches("[A-Za-z0-9\\-]+")) {
            setError(lblErrForm, "Invalid license plate format. Use letters, numbers and hyphens.");
            return;
        }
        if (type == null || type.startsWith("Select")) {
            setError(lblErrForm, "Please select a vehicle type.");
            return;
        }

        currentLicensePlate = plate.toUpperCase();
        currentVehicleType  = type;

        populateAvailableSpaces();
        activateStep(1, CARD_SPACES);
    }

    /** Returns the plate field value, returning "" if the placeholder is showing. */
    private String plateText() {
        String t = tfPlate.getText().trim();
        return t.equals(PH_PLATE) ? "" : t;
    }

    private JPanel buildStep2() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(C_BG);

        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(C_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(C_BORDER, 1, true),
                new EmptyBorder(24, 28, 24, 28)));

        // ── North: title + info line
        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setBackground(C_SURFACE);
        north.add(sectionTitle("Available Parking Spaces"), BorderLayout.NORTH);
        lblSpacesInfo = new JLabel(" ");
        lblSpacesInfo.setFont(FONT_SMALL);
        north.add(lblSpacesInfo, BorderLayout.SOUTH);
        card.add(north, BorderLayout.NORTH);

        // ── Center: table
        String[] cols = {"Space Code", "Floor", "Vehicle Type", "Status"};
        spacesModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblSpaces = new JTable(spacesModel);
        styleTable(tblSpaces);
        tblSpaces.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblSpaces.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblSpaces.getSelectedRow();
                btnReserve.setEnabled(row >= 0);
                if (row >= 0) {
                    selectedSpaceCode  = (String) spacesModel.getValueAt(row, 0);
                    selectedSpaceFloor = (String) spacesModel.getValueAt(row, 1);
                }
            }
        });
        JScrollPane scroll = new JScrollPane(tblSpaces);
        scroll.setBorder(new LineBorder(C_BORDER));
        card.add(scroll, BorderLayout.CENTER);

        // ── South: error + buttons
        lblErrSpaces = errorLabel();

        JButton btnBack = secondaryButton("← Back");
        btnBack.addActionListener(e -> {
            tblSpaces.clearSelection();
            btnReserve.setEnabled(false);
            activateStep(0, CARD_FORM);
        });

        btnReserve = primaryButton("Reserve Selected Space  →");
        btnReserve.setEnabled(false);
        btnReserve.addActionListener(e -> onReserveClicked());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setBackground(C_SURFACE);
        btnRow.add(btnBack);
        btnRow.add(btnReserve);

        JPanel south = new JPanel(new BorderLayout());
        south.setBackground(C_SURFACE);
        south.add(lblErrSpaces, BorderLayout.WEST);
        south.add(btnRow, BorderLayout.EAST);
        card.add(south, BorderLayout.SOUTH);

        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    private void populateAvailableSpaces() {
        spacesModel.setRowCount(0);
        if (controller != null) {
            List<String[]> rows = controller.getAvailableSpaces(currentVehicleType);
            for (String[] row : rows) spacesModel.addRow(row);
        }

        int count = spacesModel.getRowCount();
        if (count == 0) {
            lblSpacesInfo.setText("No spaces available for vehicle type: " + currentVehicleType);
            lblSpacesInfo.setForeground(C_ERROR);
        } else {
            lblSpacesInfo.setText(count + " space(s) found for \"" + currentVehicleType
                    + "\"  ·  License plate: " + currentLicensePlate);
            lblSpacesInfo.setForeground(C_SUCCESS);
        }

        lblErrSpaces.setText(" ");
        btnReserve.setEnabled(false);
    }

    private void onReserveClicked() {
        lblErrSpaces.setText(" ");
        if (tblSpaces.getSelectedRow() < 0) {
            setError(lblErrSpaces, "Please select a parking space from the table.");
            return;
        }

        boolean ok = (controller == null) || controller.makeReservation(
                currentLicensePlate, currentVehicleType, selectedSpaceCode);

        if (ok) {
            lblResSpace.setText(selectedSpaceCode);
            lblResFloor.setText(selectedSpaceFloor);
            lblResPlate.setText(currentLicensePlate);
            lblResType.setText(currentVehicleType);
            activateStep(2, CARD_CONFIRM);
        } else {
            setError(lblErrSpaces, "Reservation failed. The space may have just been taken. Please try again.");
        }
    }

    private JPanel buildStep3() {
        JPanel outer = centeredOuter();

        JPanel card = surfaceCard(460);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Success badge
        JLabel iconLbl = new JLabel("✓");
        iconLbl.setFont(new Font("SansSerif", Font.BOLD, 32));
        iconLbl.setForeground(Color.WHITE);
        iconLbl.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel badge = new JPanel(new GridBagLayout());
        badge.setBackground(C_SUCCESS);
        badge.setPreferredSize(new Dimension(64, 64));
        badge.setMaximumSize(new Dimension(64, 64));
        badge.setBorder(new LineBorder(C_SUCCESS, 1, true));
        badge.add(iconLbl);

        JPanel badgeWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        badgeWrapper.setBackground(C_SURFACE);
        badgeWrapper.add(badge);
        badgeWrapper.setAlignmentX(CENTER_ALIGNMENT);
        badgeWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel titleLbl = new JLabel("Reservation Confirmed!", SwingConstants.CENTER);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLbl.setForeground(C_TEXT);
        titleLbl.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subLbl = new JLabel("Your parking space has been successfully reserved.", SwingConstants.CENTER);
        subLbl.setFont(FONT_BODY);
        subLbl.setForeground(C_MUTED);
        subLbl.setAlignmentX(CENTER_ALIGNMENT);

        card.add(Box.createVerticalStrut(8));
        card.add(badgeWrapper);
        card.add(Box.createVerticalStrut(12));
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(subLbl);
        card.add(Box.createVerticalStrut(22));
        card.add(hDivider());
        card.add(Box.createVerticalStrut(16));

        // Detail rows
        lblResSpace = detailValueLabel();
        lblResFloor = detailValueLabel();
        lblResPlate = detailValueLabel();
        lblResType  = detailValueLabel();

        card.add(detailRow("Parking Space", lblResSpace));
        card.add(Box.createVerticalStrut(10));
        card.add(detailRow("Floor",         lblResFloor));
        card.add(Box.createVerticalStrut(10));
        card.add(detailRow("License Plate", lblResPlate));
        card.add(Box.createVerticalStrut(10));
        card.add(detailRow("Vehicle Type",  lblResType));
        card.add(Box.createVerticalStrut(22));
        card.add(hDivider());
        card.add(Box.createVerticalStrut(20));

        // Action buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        btnRow.setBackground(C_SURFACE);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btnRow.setAlignmentX(CENTER_ALIGNMENT);

        JButton btnAnother = primaryButton("Make Another Reservation");
        btnAnother.addActionListener(e -> resetToStep1());

        JButton btnCancel = secondaryButton("View My Reservations");

        btnCancel.addActionListener(e -> {
            if (controller != null) {
                firePropertyChange("navigate", null, "CANCEL_RESERVATION_VIEW");
            }
        });

        btnRow.add(btnCancel);
        btnRow.add(btnAnother);
        card.add(btnRow);

        outer.add(card);
        return outer;
    }

    private void resetToStep1() {
        tfPlate.setText(PH_PLATE);
        tfPlate.setForeground(C_MUTED);
        cbType.setSelectedIndex(0);
        lblErrForm.setText(" ");
        spacesModel.setRowCount(0);
        selectedSpaceCode  = null;
        selectedSpaceFloor = null;
        activateStep(0, CARD_FORM);
    }

    private JPanel centeredOuter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        p.setBackground(C_BG);
        return p;
    }

    private JPanel surfaceCard(int width) {
        JPanel p = new JPanel();
        p.setBackground(C_SURFACE);
        p.setPreferredSize(new Dimension(width, 400));
        p.setMinimumSize(new Dimension(width, 300));
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(C_BORDER, 1, true),
                new EmptyBorder(28, 32, 28, 32)));
        return p;
    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_SECT);
        l.setForeground(C_TEXT);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(C_TEXT);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JTextField styledTextField(String placeholder) {
        JTextField f = new JTextField();
        f.setFont(FONT_BODY);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(C_BORDER, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        f.setText(placeholder);
        f.setForeground(C_MUTED);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (f.getText().equals(placeholder)) { f.setText(""); f.setForeground(C_TEXT); }
            }
            public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) { f.setText(placeholder); f.setForeground(C_MUTED); }
            }
        });
        return f;
    }

    private JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BTN);
        b.setBackground(C_PRIMARY);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(10, 22, 10, 22));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(C_PRIMARY_DK); }
            public void mouseExited (MouseEvent e) { b.setBackground(C_PRIMARY);    }
        });
        return b;
    }

    private JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BTN);
        b.setBackground(C_SURFACE);
        b.setForeground(C_PRIMARY);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(C_PRIMARY, 1, true),
                new EmptyBorder(9, 20, 9, 20)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JLabel errorLabel() {
        JLabel l = new JLabel(" ");
        l.setFont(FONT_SMALL);
        l.setForeground(C_ERROR);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private void setError(JLabel lbl, String msg) {
        lbl.setText("⚠  " + msg);
        lbl.setForeground(C_ERROR);
    }

    private JLabel detailValueLabel() {
        JLabel l = new JLabel("-");
        l.setFont(FONT_LABEL);
        l.setForeground(C_TEXT);
        return l;
    }

    private JPanel detailRow(String labelText, JLabel value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(C_SURFACE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        row.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_BODY);
        lbl.setForeground(C_MUTED);
        row.add(lbl,   BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    private JSeparator hDivider() {
        JSeparator s = new JSeparator();
        s.setForeground(C_BORDER);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    private void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(C_SEL_BG);
        table.setSelectionForeground(C_TEXT);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(FONT_LABEL);
        table.getTableHeader().setBackground(C_BG);
        table.getTableHeader().setForeground(C_MUTED);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBorder(new MatteBorder(0, 0, 1, 0, C_BORDER));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? C_SURFACE : C_ROW_ALT);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                return this;
            }
        });
    }
}