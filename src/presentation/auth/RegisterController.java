package presentation.auth;

import business.RegisterManager;
import business.SessionManager;
import business.SpaceManager;
import business.UserManager;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Controller de la pantalla de registre. Valida les dades del formulari, comproba que
 * l'usuari no existeixi i el crea a la base de dades. Tot en un SwingWorker per no bloquejar la UI.
 */
public class RegisterController implements ActionListener {
    private AuthController authController;
    private RegisterView view;
    private RegisterManager model;
    private UserManager userManager;
    private SessionManager sessionManager;
    private SpaceManager spaceManager;

    /**
     * Crea el controller de registre amb totes les dependencias.
     * @param view vista del formulari de registre
     * @param model manager per validar les dades del formulari
     * @param userManager manager per registrar l'usuari a la bbdd
     * @param sessionManager manager de sessio
     * @param spaceManager manager de places
     * @param authController controller principal per navegar entre pantalles
     */
    public RegisterController(RegisterView view, RegisterManager model, UserManager userManager,
                              SessionManager sessionManager, SpaceManager spaceManager, AuthController authController) {
        this.view = view;
        this.model = model;
        this.userManager = userManager;
        this.sessionManager = sessionManager;
        this.spaceManager = spaceManager;
        this.authController = authController;
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getActionCommand().equals(RegisterView.CREATE_ACCOUNT_COMMAND)) {
            registerUser();
        } else if (event.getActionCommand().equals(RegisterView.GO_TO_LOGIN_COMMAND)) {
            goToLogin();
        }
    }

    private void registerUser() {
        String username = view.getUsername();
        String email = view.getEmail();
        String password = view.getPassword();
        String repeatPassword = view.getPasswordRepeat();

        String validationMessage = model.validateUser(username, email, password, repeatPassword);

        if (!validationMessage.equals("OK")) {
            view.showError(validationMessage);
            return;
        }

        // igual que el login, ho fem en background per no bloquejar la pantalla
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                try {
                    // primer comprovem si ja existeix l'usuari
                    if (userManager.existsUser(username, email)) {
                        return "EXISTS";
                    }
                    boolean inserted = userManager.register(username, email, password);
                    if (inserted) {
                        return "SUCCESS";
                    }
                    return "FAILED";
                } catch (Exception e) {
                    e.printStackTrace();
                    return "DB_ERROR";
                }
            }

            @Override
            protected void done() {
                try {
                    String result = get();

                    if ("SUCCESS".equals(result)) {
                        UserManager.LoginResult loginResult = userManager.login(username, password);
                        if (loginResult == null || loginResult.getUser() == null) {
                            JOptionPane.showMessageDialog(view, "Compte creat correctament, pero no s'ha pogut iniciar la sessio automàticament.", "Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        sessionManager.login(loginResult.getUser());
                        JOptionPane.showMessageDialog(view, "Compte creat correctament!\nAccedint al teu dashboard.", "Exit", JOptionPane.INFORMATION_MESSAGE);
                        view.closeView();
                        authController.showUserDashboard();
                    } else if ("EXISTS".equals(result)) {
                        JOptionPane.showMessageDialog(view, "Usuari o email ja existeix", "Error", JOptionPane.ERROR_MESSAGE);
                    } else if ("DB_ERROR".equals(result)) {
                        JOptionPane.showMessageDialog(view, "Error connexio base de dades.\nVerifica que MySQL estigui executant-se.", "Error BD", JOptionPane.ERROR_MESSAGE);
                    } else if ("FAILED".equals(result)) {
                        JOptionPane.showMessageDialog(view, "No s'ha pogut guardar l'usuari", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(view, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    private void goToLogin() {
        LoginView loginView = new LoginView();
        LoginController loginControler = new LoginController(loginView, userManager, sessionManager, spaceManager, authController);
        loginView.registerController(loginControler);
        loginView.showView();
        view.closeView();
    }
}
