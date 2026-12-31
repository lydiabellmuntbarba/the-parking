package presentation.user;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;


/**
 * Vista del panell per cancelar reserves. Mostra la llista de reserves actives de l'usuari
 * i permet cancelar-ne una confirmant la matricula del vehicle.
 */
public class CancelReservationView extends JPanel {

    private static final Color C_PRIMARY    = new Color(0x5B5FEF);
    private static final Color C_PRIMARY_DK = new Color(0x4A4FD8);
    private static final Color C_BG         = new Color(0xF0F2FF);
    private static final Color C_SURFACE    = Color.WHITE;
    private static final Color C_TEXT       = new Color(0x1E293B);
    private static final Color C_MUTED      = new Color(0x64748B);
    private static final Color C_BORDER     = new Color(0xE2E8F0);
    private static final Color C_SUCCESS    = new Color(0x22C55E);
    private static final Color C_ERROR      = new Color(0xEF4444);
    private static final Color C_WARN_BG    = new Color(0xFFFBEB);
    private static final Color C_WARN_BORD  = new Color(0xFCD34D);
    private static final Color C_ROW_ALT    = new Color(0xF8F9FF);
    private static final Color C_SEL_BG     = new Color(0xEEEFFC);
    private static final Color C_DANGER     = new Color(0xDC2626);
    private static final Color C_DANGER_DK  = new Color(0xB91C1C);



    private static final Font FONT_TITLE  = new Font("SansSerif", Font.BOLD,  20);
    private static final Font FONT_SECT   = new Font("SansSerif", Font.BOLD,  15);
    private static final Font FONT_LABEL  = new Font("SansSerif", Font.BOLD,  13);
    private static final Font FONT_BODY   = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_SMALL  = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_BTN    = new Font("SansSerif", Font.BOLD,  13);

    private static final int COL_CODE  = 0;
    private static final int COL_FLOOR = 1;
    private static final int COL_TYPE  = 2;
    private static final int COL_PLATE = 3;
    private static final int COL_DATE  = 4;
    private static final String[] TABLE_COLS =
            {"Space Code", "Floor", "Vehicle Type", "License Plate", "Date"};

    private IReservationController controller;

    private DefaultTableModel tableModel;
    private JTable            table;
    private JButton           btnCancel;
    private JLabel            lblStatus;
    private JLabel            lblCount;

    /**
     * Crea el panell de cancelació de reserves i construeix la interficie grafica.
     */
    public CancelReservationView() {
        setLayout(new BorderLayout());
        setBackground(C_BG);
        setBorder(new EmptyBorder(28, 36, 28, 36));
        buildUI();
    }

    /**
     * Assigna el controller que gestiona les operacions de reserves d'aquesta vista.
     * @param controller controller de reserves a assignar
     */
    public void setController(IReservationController controller) {
        this.controller = controller;
    }

    /**
     * Recarrega la llista de reserves actives de l'usuari i actualitza la taula.
     */
    public void refresh() {
        loadReservations();
    }


    private void buildUI() {
        add(buildPageHeader(), BorderLayout.NORTH);
        add(buildMainCard(),   BorderLayout.CENTER);
    }


    private JPanel buildPageHeader() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel title = new JLabel("My Reservations");
        title.setFont(FONT_TITLE);
        title.setForeground(C_TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Select a reservation from the list below to cancel it");
        sub.setFont(FONT_BODY);
        sub.setForeground(C_MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        p.add(title);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        return p;
    }

    private JPanel buildMainCard() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(C_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(C_BORDER, 1, true),
                new EmptyBorder(24, 28, 24, 28)));

        card.add(buildCardNorth(), BorderLayout.NORTH);
        card.add(buildTableScroll(), BorderLayout.CENTER);
        card.add(buildCardSouth(), BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildCardNorth() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_SURFACE);

        JLabel title = new JLabel("Active Reservations");
        title.setFont(FONT_SECT);
        title.setForeground(C_TEXT);

        lblCount = new JLabel("0 reservations");
        lblCount.setFont(FONT_SMALL);
        lblCount.setForeground(C_MUTED);

        JButton btnRefresh = ghostButton("⟳  Refresh");
        btnRefresh.addActionListener(e -> loadReservations());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setBackground(C_SURFACE);
        right.add(lblCount);
        right.add(btnRefresh);

        p.add(title, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private JScrollPane buildTableScroll() {
        tableModel = new DefaultTableModel(TABLE_COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                btnCancel.setEnabled(table.getSelectedRow() >= 0);
                lblStatus.setText(" ");
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(C_BORDER));
        scroll.setPreferredSize(new Dimension(0, 260));
        return scroll;
    }

    private JPanel buildCardSouth() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(C_SURFACE);

        JPanel warn = buildWarningNote(
                "⚠  Cancellation requires confirmation with the vehicle's license plate.");
        p.add(warn, BorderLayout.NORTH);

        // Status + button row
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(C_SURFACE);

        lblStatus = new JLabel(" ");
        lblStatus.setFont(FONT_SMALL);
        row.add(lblStatus, BorderLayout.WEST);

        btnCancel = dangerButton("Cancel Selected Reservation");
        btnCancel.setEnabled(false);
        btnCancel.addActionListener(e -> onCancelClicked());

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnWrap.setBackground(C_SURFACE);
        btnWrap.add(btnCancel);
        row.add(btnWrap, BorderLayout.EAST);

        p.add(row, BorderLayout.SOUTH);
        return p;
    }

    private void loadReservations() {
        tableModel.setRowCount(0);
        lblStatus.setText(" ");
        btnCancel.setEnabled(false);

        if (controller != null) {
            List<String[]> rows = controller.getUserReservations(controller.getCurrentUsername());
            for (String[] row : rows) tableModel.addRow(row);
        } else {
            // Demo data shown when no controller is wired yet
            tableModel.addRow(new Object[]{"A-102", "Floor 1", "Car",        "ABC-1234", "2026-04-17"});
            tableModel.addRow(new Object[]{"B-201", "Floor 2", "Motorcycle", "XYZ-9999", "2026-04-15"});
        }

        int n = tableModel.getRowCount();
        lblCount.setText(n == 0 ? "No active reservations"
                : n + " active reservation" + (n == 1 ? "" : "s"));
    }

    private void onCancelClicked() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        String spaceCode = (String) tableModel.getValueAt(row, COL_CODE);
        String floor     = (String) tableModel.getValueAt(row, COL_FLOOR);
        String type      = (String) tableModel.getValueAt(row, COL_TYPE);
        String plate     = (String) tableModel.getValueAt(row, COL_PLATE);
        String date      = (String) tableModel.getValueAt(row, COL_DATE);

        boolean confirmed = showConfirmationDialog(spaceCode, floor, type, plate, date);
        if (!confirmed) return;

        boolean ok = (controller == null) || controller.cancelReservation(spaceCode, plate);

        if (ok) {
            tableModel.removeRow(row);
            btnCancel.setEnabled(false);
            int n = tableModel.getRowCount();
            lblCount.setText(n == 0 ? "No active reservations"
                    : n + " active reservation" + (n == 1 ? "" : "s"));
            setStatus("✓  Reservation for space " + spaceCode + " cancelled successfully.", C_SUCCESS);
        } else {
            setStatus("⚠  Could not cancel the reservation. The license plate did not match.", C_ERROR);
        }
    }


    private boolean showConfirmationDialog(
            String spaceCode, String floor, String type, String expectedPlate, String date) {

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Confirm Cancellation", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(C_SURFACE);
        root.setBorder(new EmptyBorder(28, 32, 24, 32));

        // Title
        JLabel titleLbl = new JLabel("Cancel Reservation");
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        titleLbl.setForeground(C_TEXT);
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subLbl = new JLabel("Please review the details and confirm.");
        subLbl.setFont(FONT_BODY);
        subLbl.setForeground(C_MUTED);
        subLbl.setAlignmentX(LEFT_ALIGNMENT);

        root.add(titleLbl);
        root.add(Box.createVerticalStrut(4));
        root.add(subLbl);
        root.add(Box.createVerticalStrut(18));
        root.add(hDivider());
        root.add(Box.createVerticalStrut(16));

        // Reservation summary
        root.add(dialogDetailRow("Space Code",    spaceCode));
        root.add(Box.createVerticalStrut(8));
        root.add(dialogDetailRow("Floor",         floor));
        root.add(Box.createVerticalStrut(8));
        root.add(dialogDetailRow("Vehicle Type",  type));
        root.add(Box.createVerticalStrut(8));
        root.add(dialogDetailRow("Reserved Date", date));
        root.add(Box.createVerticalStrut(18));
        root.add(hDivider());
        root.add(Box.createVerticalStrut(18));

        // Confirmation instructions
        JLabel instrLbl = new JLabel("Enter the license plate to confirm cancellation:");
        instrLbl.setFont(FONT_LABEL);
        instrLbl.setForeground(C_TEXT);
        instrLbl.setAlignmentX(LEFT_ALIGNMENT);

        JTextField tfConfirmPlate = new JTextField();
        tfConfirmPlate.setFont(FONT_BODY);
        tfConfirmPlate.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfConfirmPlate.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(C_BORDER, 1, true),
                new EmptyBorder(8, 12, 8, 12)));

        JLabel errLbl = new JLabel(" ");
        errLbl.setFont(FONT_SMALL);
        errLbl.setForeground(C_ERROR);
        errLbl.setAlignmentX(LEFT_ALIGNMENT);

        root.add(instrLbl);
        root.add(Box.createVerticalStrut(8));
        root.add(tfConfirmPlate);
        root.add(Box.createVerticalStrut(6));
        root.add(errLbl);
        root.add(Box.createVerticalStrut(20));

        // Buttons
        final boolean[] result = {false};

        JButton btnConfirm = dangerButton("Yes, Cancel Reservation");
        JButton btnGoBack  = secondaryButton("Keep Reservation");

        btnConfirm.addActionListener(e -> {
            String entered = tfConfirmPlate.getText().trim().toUpperCase();
            if (entered.isEmpty()) {
                errLbl.setText("⚠  Please enter the license plate.");
                return;
            }
            if (!entered.equals(expectedPlate.toUpperCase())) {
                errLbl.setText("⚠  License plate does not match. Cancellation rejected.");
                tfConfirmPlate.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(C_ERROR, 1, true),
                        new EmptyBorder(8, 12, 8, 12)));
                return;
            }
            result[0] = true;
            dialog.dispose();
        });

        btnGoBack.addActionListener(e -> dialog.dispose());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setBackground(C_SURFACE);
        btnRow.setAlignmentX(LEFT_ALIGNMENT);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btnRow.add(btnGoBack);
        btnRow.add(btnConfirm);
        root.add(btnRow);

        // Allow pressing Enter to confirm
        tfConfirmPlate.addActionListener(e -> btnConfirm.doClick());

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(440, dialog.getHeight()));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        return result[0];
    }


    private JPanel buildWarningNote(String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setBackground(C_WARN_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(C_WARN_BORD, 1, true),
                new EmptyBorder(8, 14, 8, 14)));

        JLabel l = new JLabel(text);
        l.setFont(FONT_SMALL);
        l.setForeground(new Color(0x92400E));
        p.add(l);
        return p;
    }

    private JPanel dialogDetailRow(String labelText, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(C_SURFACE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        row.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_BODY);
        lbl.setForeground(C_MUTED);

        JLabel val = new JLabel(value);
        val.setFont(FONT_LABEL);
        val.setForeground(C_TEXT);

        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.EAST);
        return row;
    }

    private void setStatus(String msg, Color color) {
        lblStatus.setText(msg);
        lblStatus.setForeground(color);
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

    private JButton dangerButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BTN);
        b.setBackground(C_DANGER);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(10, 22, 10, 22));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(C_DANGER_DK); }
            public void mouseExited (MouseEvent e) { b.setBackground(C_DANGER);    }
        });
        return b;
    }

    private JButton ghostButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_SMALL);
        b.setBackground(C_SURFACE);
        b.setForeground(C_PRIMARY);
        b.setOpaque(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(C_BORDER, 1, true),
                new EmptyBorder(5, 12, 5, 12)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JSeparator hDivider() {
        JSeparator s = new JSeparator();
        s.setForeground(C_BORDER);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        s.setAlignmentX(LEFT_ALIGNMENT);
        return s;
    }

    private void styleTable(JTable t) {
        t.setFont(FONT_BODY);
        t.setRowHeight(42);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(C_SEL_BG);
        t.setSelectionForeground(C_TEXT);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setFont(FONT_LABEL);
        t.getTableHeader().setBackground(C_BG);
        t.getTableHeader().setForeground(C_MUTED);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setBorder(new MatteBorder(0, 0, 1, 0, C_BORDER));
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? C_SURFACE : C_ROW_ALT);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                return this;
            }
        });
    }
}
