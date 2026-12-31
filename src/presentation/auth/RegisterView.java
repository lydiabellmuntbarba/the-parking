package presentation.auth;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Vista de la pantalla de registre. Mostra el formulari per crear un compte nou amb
 * nom d'usuari, email, contrasenya i confirmació de contrasenya.
 */
public class RegisterView extends JFrame {

    public static final String CREATE_ACCOUNT_COMMAND = "CREATE_ACCOUNT";
    public static final String GO_TO_LOGIN_COMMAND = "GO_TO_LOGIN";
    private JButton btnGoToLogin;
    private JTextField txtUsername;
    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JPasswordField txtPasswordRepeat;
    private JButton btnCreateAccount;
    private JLabel lblMessage;

    /**
     * Crea la finestra de registre amb tots els components del formulari.
     */
    public RegisterView() {
        initUI();
    }

    /**
     * Fa visible la finestra de registre.
     */
    public void showView() {
        setVisible(true);
    }

    /**
     * Registra el controller que gestionara els events dels botons.
     * @param controller listener a registrar als botons de crear compte i d'anar al login
     */
    public void registerController(ActionListener controller) {
        btnCreateAccount.addActionListener(controller);
        btnGoToLogin.addActionListener(controller);
    }

    private void initUI() {
        // creacio finestra
        setTitle("Create Account");
        setSize(520, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        //creacio panell
        JPanel backgroundPanel = new JPanel(new GridBagLayout());
        backgroundPanel.setBackground(new Color(236, 240, 248));

        //panell principal blanc pel formulari
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        cardPanel.setPreferredSize(new Dimension(420, 700));

        JLabel lblIcon = new JLabel("ParkingLS");
        lblIcon.setFont(new Font("SansSerif", Font.PLAIN, 30));
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitle = new JLabel("Create Account");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblTitle.setForeground(new Color(30, 30, 30));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Join our parking");
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblSubtitle.setForeground(Color.GRAY);
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(25, 0, 20, 0));

        //creacio del objectes
        txtUsername = new JTextField();
        txtEmail = new JTextField();
        txtPassword = new JPasswordField();
        txtPasswordRepeat = new JPasswordField();

        formPanel.add(createFieldPanel("User", txtUsername));
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(createFieldPanel("Email", txtEmail));
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(createFieldPanel("Pasword", txtPassword));
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(createFieldPanel("Repeat Pasword", txtPasswordRepeat));

        btnCreateAccount = new JButton("Create Account");
        btnCreateAccount.setActionCommand(CREATE_ACCOUNT_COMMAND);
        btnCreateAccount.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCreateAccount.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnCreateAccount.setPreferredSize(new Dimension(360, 45));
        btnCreateAccount.setBackground(new Color(93, 63, 211));
        btnCreateAccount.setForeground(Color.WHITE);
        btnCreateAccount.setFocusPainted(false);
        btnCreateAccount.setFont(new Font("SansSerif", Font.BOLD, 14));

        btnGoToLogin = new JButton("Already have an account? Sign In");
        btnGoToLogin.setActionCommand(GO_TO_LOGIN_COMMAND);
        btnGoToLogin.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btnGoToLogin.setForeground(Color.GRAY);
        btnGoToLogin.setBackground(Color.WHITE);
        btnGoToLogin.setBorderPainted(false);
        btnGoToLogin.setFocusPainted(false);
        btnGoToLogin.setContentAreaFilled(false);
        btnGoToLogin.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea requirements = new JTextArea(
                "Password Requirements:\n" +
                        "• At least 8 characters long\n" +
                        "• Contains uppercase and lowercase letters\n" +
                        "• Contains at least one number"
        );
        requirements.setEditable(false);
        requirements.setFocusable(false);
        requirements.setBackground(Color.WHITE);
        requirements.setFont(new Font("SansSerif", Font.PLAIN, 12));
        requirements.setForeground(Color.DARK_GRAY);
        requirements.setBorder(null);
        requirements.setLineWrap(true);
        requirements.setWrapStyleWord(true);
        requirements.setAlignmentX(Component.CENTER_ALIGNMENT);
        requirements.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        lblMessage = new JLabel(" ");
        lblMessage.setForeground(Color.RED);
        lblMessage.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblMessage.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardPanel.add(lblIcon);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(lblTitle);
        cardPanel.add(Box.createVerticalStrut(8));
        cardPanel.add(lblSubtitle);
        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(formPanel);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(btnCreateAccount);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(lblMessage);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(btnGoToLogin);
        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(new JSeparator());
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(requirements);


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
     * @return {@code String} amb el nom d'usuari introduit al formulari
     */
    public String getUsername() {
        return txtUsername.getText().trim();
    }

    /**
     * @return {@code String} amb el correu electronic introduit al formulari
     */
    public String getEmail() {
        return txtEmail.getText().trim();
    }

    /**
     * @return {@code String} amb la contrasenya introduida al formulari
     */
    public String getPassword() {
        return new String(txtPassword.getPassword());
    }

    /**
     * @return {@code String} amb la confirmacio de contrasenya introduida al formulari
     */
    public String getPasswordRepeat() {
        return new String(txtPasswordRepeat.getPassword());
    }

    /**
     * @return el {@code JButton} de crear compte
     */
    public JButton getBtnLogin() {
        return btnCreateAccount;
    }

    /**
     * Mostra un missatge informatiu al formulari.
     * @param message text a mostrar
     */
    public void showMessage(String message) {
        lblMessage.setText(message);
    }

    /**
     * Buida tots els camps del formulari de registre.
     */
    public void clearFields() {
        txtUsername.setText("");
        txtEmail.setText("");
        txtPassword.setText("");
        txtPasswordRepeat.setText("");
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
     * Tanca la finestra de registre.
     */
    public void closeView() {
        dispose();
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
}