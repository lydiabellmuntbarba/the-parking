package presentation.auth;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Vista de la pantalla de login. Mostra el formulari amb camp de nom/email i contrasenya.
 */
public class LoginView extends JFrame {

    public static final String LOGIN_COMMAND = "LOGIN";
    public static final String GO_TO_REGISTER_COMMAND = "GO_TO_REGISTER";

    private JTextField txtUser;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnGoToRegister;
    private JLabel lblMessage;

    /**
     * Crea la finestra de login amb tots els components del formulari.
     */
    public LoginView() {
        setTitle("Login");
        setSize(520, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel backgroundPanel = new JPanel(new GridBagLayout());
        backgroundPanel.setBackground(new Color(236, 240, 248));

        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        cardPanel.setPreferredSize(new Dimension(420, 700));

        JLabel lblIcon = new JLabel("ParkingLS");
        lblIcon.setFont(new Font("SansSerif", Font.PLAIN, 30));
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitle = new JLabel("Login");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblTitle.setForeground(new Color(30, 30, 30));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(25, 0, 20, 0));

        txtUser = new JTextField();
        txtPassword = new JPasswordField();

        formPanel.add(createFieldPanel("User or Email", txtUser));
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(createFieldPanel("Password", txtPassword));

        btnLogin = new JButton("Login");
        btnLogin.setActionCommand(LOGIN_COMMAND);
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnLogin.setPreferredSize(new Dimension(360, 45));
        btnLogin.setBackground(new Color(93, 63, 211));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 14));

        lblMessage = new JLabel(" ");
        lblMessage.setForeground(Color.RED);
        lblMessage.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblMessage.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnGoToRegister = new JButton("Don't you have an account? Register");
        btnGoToRegister.setActionCommand(GO_TO_REGISTER_COMMAND);
        btnGoToRegister.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btnGoToRegister.setForeground(Color.GRAY);
        btnGoToRegister.setBackground(Color.WHITE);
        btnGoToRegister.setBorderPainted(false);
        btnGoToRegister.setFocusPainted(false);
        btnGoToRegister.setContentAreaFilled(false);
        btnGoToRegister.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardPanel.add(lblIcon);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(lblTitle);
        cardPanel.add(Box.createVerticalStrut(8));
        cardPanel.add(formPanel);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(btnLogin);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(btnGoToRegister);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(lblMessage);

        backgroundPanel.add(cardPanel);
        add(backgroundPanel);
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
     * Registra el controller que gestionara els events dels botons.
     * @param controller listener a registrar als botons de login i de registre
     */
    public void registerController(ActionListener controller) {
        btnLogin.addActionListener(controller);
        btnGoToRegister.addActionListener(controller);
    }

    /**
     * Fa visible la finestra de login.
     */
    public void showView() {
        setVisible(true);
    }

    /**
     * @return {@code String} amb el nom d'usuari o email introduit al formulari
     */
    public String getUsername() {
        return txtUser.getText().trim();
    }

    /**
     * @return {@code String} amb la contrasenya introduida al formulari
     */
    public String getPassword() {
        return new String(txtPassword.getPassword());
    }

    /**
     * Mostra un missatge d'error al formulari.
     * @param message text de l'error a mostrar
     */
    public void showError(String message) {
        lblMessage.setForeground(Color.RED);
        lblMessage.setText(message);
        lblMessage.revalidate();
        lblMessage.repaint();
    }

    /**
     * Mostra un missatge d'exit al formulari.
     * @param message text de l'exit a mostrar
     */
    public void showSuccess(String message) {
        lblMessage.setForeground(new Color(0, 130, 0));
        lblMessage.setText(message);
        lblMessage.revalidate();
        lblMessage.repaint();
    }

    /**
     * Tanca la finestra de login.
     */
    public void closeView() {
        dispose();
    }
}