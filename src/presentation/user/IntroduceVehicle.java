package presentation.user;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Vista del dialeg d'entrada de vehicles. Permet introduir la matricula i seleccionar
 * el tipus de vehicle per processar l'entrada al parking.
 */
public class IntroduceVehicle extends JFrame {

    public static final String VEHICLE_COMMAND = "VEHICLE";

    private final JTextField txtPlate;
    private final String fixedVehicleType;
    private final JComboBox<String> cbType;
    private final JButton btnCheckReservation;
    private final JLabel lblMessage;
    private final JLabel lblVehicleTypeValue;

    /**
     * Crea el dialeg d'entrada de vehicles sense tipus de vehicle fix.
     */
    public IntroduceVehicle() {
        this(null);
    }

    /**
     * Crea el dialeg d'entrada de vehicles. Si es passa un tipus de vehicle fix
     * s'oculta el selector i es mostra directament el tipus preseleccionat.
     * @param fixedVehicleType tipus de vehicle preseleccionat, o null per mostrar el selector
     */
    public IntroduceVehicle(String fixedVehicleType) {
        setTitle("Enter Vehicle");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(520, 470);
        setLocationRelativeTo(null);
        setResizable(false);
        this.fixedVehicleType = normalizeVehicleType(fixedVehicleType);

        JPanel backgroundPanel = new JPanel(new GridBagLayout());
        backgroundPanel.setBackground(new Color(236, 240, 248));

        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        cardPanel.setPreferredSize(new Dimension(420, 360));


        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(25, 0, 20, 0));

        txtPlate = new JTextField();
        cbType = new JComboBox<>(new String[]{"Select vehicle type...", "CAR", "MOTORCYCLE", "LARGE_VEHICLE"});
        lblVehicleTypeValue = new JLabel();
        lblVehicleTypeValue.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblVehicleTypeValue.setAlignmentX(Component.CENTER_ALIGNMENT);

        boolean hasFixedVehicleType = this.fixedVehicleType != null && !this.fixedVehicleType.isBlank();

        formPanel.add(createFieldPanel("Plate", txtPlate));
        formPanel.add(Box.createVerticalStrut(15));
        if (hasFixedVehicleType) {
            lblVehicleTypeValue.setText(formatVehicleTypeLabel(this.fixedVehicleType));
            formPanel.add(createFieldPanel("Vehicle Type", lblVehicleTypeValue));
        } else {
            formPanel.add(createFieldPanel("Vehicle Type", cbType));
        }
        formPanel.add(Box.createVerticalStrut(15));

        btnCheckReservation = new JButton("Enter Parking");
        btnCheckReservation.setActionCommand(VEHICLE_COMMAND);
        btnCheckReservation.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCheckReservation.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnCheckReservation.setPreferredSize(new Dimension(360, 45));
        btnCheckReservation.setBackground(new Color(93, 63, 211));
        btnCheckReservation.setForeground(Color.WHITE);
        btnCheckReservation.setFocusPainted(false);
        btnCheckReservation.setFont(new Font("SansSerif", Font.BOLD, 14));

        lblMessage = new JLabel(" ");
        lblMessage.setForeground(Color.RED);
        lblMessage.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblMessage.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardPanel.add(formPanel);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(btnCheckReservation);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(lblMessage);

        backgroundPanel.add(cardPanel);
        setContentPane(backgroundPanel);
    }


    private JPanel createFieldPanel(String labelText, JComponent field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setPreferredSize(new Dimension(360, 38));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);

        return panel;
    }




    /**
     * Fa visible la finestra del dialeg d'entrada.
     */
    public void showView() {
        setVisible(true);
    }

    /**
     * Registra el controller que processara l'entrada del vehicle quan es prem el boto.
     * @param controller listener per al boto d'entrada
     */
    public void registerController(ActionListener controller) {
        btnCheckReservation.addActionListener(controller);
    }

    /**
     * @return la matricula introduida a l'input de text
     */
    public String getPlate() {
        return txtPlate.getText().trim();
    }

    /**
     * @return el tipus de vehicle seleccionat o fixat, null si no s'ha seleccionat cap
     */
    public String getVehicleType() {
        if (fixedVehicleType != null && !fixedVehicleType.isBlank()) {
            return fixedVehicleType;
        }

        Object selected = cbType.getSelectedItem();
        if (selected == null) {
            return null;
        }

        String value = selected.toString().trim();
        if (value.isEmpty() || value.startsWith("Select")) {
            return null;
        }

        return value;
    }

    private String normalizeVehicleType(String vehicleType) {
        if (vehicleType == null) {
            return null;
        }

        String value = vehicleType.trim();
        if (value.isEmpty()) {
            return null;
        }

        if (value.equalsIgnoreCase("Regular") || value.equalsIgnoreCase("CAR")) {
            return "CAR";
        }
        if (value.equalsIgnoreCase("Motorcycle") || value.equalsIgnoreCase("MOTORCYCLE")) {
            return "MOTORCYCLE";
        }
        if (value.equalsIgnoreCase("Large") || value.equalsIgnoreCase("Large Vehicle") || value.equalsIgnoreCase("LARGE_VEHICLE")) {
            return "LARGE_VEHICLE";
        }
        return value;
    }

    private String formatVehicleTypeLabel(String vehicleType) {
        if (vehicleType == null) {
            return "-";
        }

        switch (vehicleType) {
            case "CAR":
                return "Car";
            case "MOTORCYCLE":
                return "Motorcycle";
            case "LARGE_VEHICLE":
                return "Large Vehicle";
            default:
                return vehicleType;
        }
    }

    /**
     * Mostra un missatge d'error a la part inferior del formulari.
     * @param message missatge d'error a mostrar
     */
    public void showError(String message) {
        lblMessage.setForeground(Color.RED);
        lblMessage.setText(message);
        lblMessage.revalidate();
        lblMessage.repaint();
    }

    /**
     * Mostra un missatge d'exit a la part inferior del formulari.
     * @param message missatge d'exit a mostrar
     */
    public void showSuccess(String message) {
        lblMessage.setForeground(new Color(0, 130, 0));
        lblMessage.setText(message);
        lblMessage.revalidate();
        lblMessage.repaint();
    }

    /**
     * Tanca i allibera la finestra del dialeg.
     */
    public void closeView() {
        dispose();
    }
}
