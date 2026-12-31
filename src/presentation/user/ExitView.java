package presentation.user;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Vista del panell de sortida de vehicles. Mostra el camp per introduir la matricula
 * i el botó per registrar la sortida del parking.
 */
public class ExitView extends JPanel {
    public static final String EXIT_VEHICLE_COMMAND = "EXIT_VEHICLE_COMMAND";

    private JTextField jtPlate;
    private JButton jbExit;

    /**
     * Crea el panell de sortida de vehicles amb el camp de matricula i el boto de sortida.
     */
    public ExitView() {
        super(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel jlTitle = new JLabel("Exit Vehicle:");
        jlTitle.setFont(new Font("SansSerif", Font.BOLD, 16));

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);
        container.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel jlPlate = new JLabel("Enter Vehicle Plate: ");
        jlPlate.setFont(new Font("SansSerif", Font.PLAIN, 16));
        jtPlate = new JTextField();
        jtPlate.setFont(new Font("SansSerif", Font.PLAIN, 16));
        jbExit = new JButton("Exit");
        jbExit.setBackground(Color.RED);
        jbExit.setForeground(Color.WHITE);
        jbExit.setBorder(BorderFactory.createEmptyBorder(15, 75, 15, 75));
        jbExit.setActionCommand(EXIT_VEHICLE_COMMAND);

        container.add(jlPlate, BorderLayout.WEST);
        container.add(jtPlate, BorderLayout.CENTER);
        container.add(jbExit, BorderLayout.EAST);

        add(jlTitle, BorderLayout.NORTH);
        add(container, BorderLayout.CENTER);
    }

    /**
     * @return la matricula introduida a l'input de text
     */
    public String getPlate() {
        return jtPlate.getText().trim();
    }

    /**
     * Buida el camp de matricula.
     */
    public void clearPlateText() {
        jtPlate.setText("");
    }

    /**
     * Mostra un dialeg informant que el vehicle ha sortit correctament del parking.
     */
    public void showSuccessMessage() {
        // Mostra missatge informant que s'ha alliberat la plaça
        JOptionPane.showMessageDialog(
                this,
                "The Vehicle with plate [" + jtPlate.getText().trim() + "] exited the parking successfully!",
                "Exit successful",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Mostra un dialeg d'error amb el missatge indicat.
     * @param message missatge d'error a mostrar
     */
    public void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Exit denied",
                JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Mostra un dialeg d'error indicant que no s'ha trobat cap vehicle amb la matricula introduida.
     */
    public void showErrorMessage() {
        // Mostra missatge informant que NO existeix cap vehicle aparcat amb la matrícula introduïda
        showErrorMessage("No Vehicle found with plate: [" + jtPlate.getText().trim() + "]");
    }

    /**
     * Registra el listener del boto de sortida.
     * @param actionListener listener per al boto de sortida
     */
    public void registerController(ActionListener actionListener) {
        jbExit.addActionListener(actionListener);
    }
}
