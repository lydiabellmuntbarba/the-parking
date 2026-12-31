package presentation.auth;

import business.*;
import presentation.notification.NotificationController;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Controller de la pantalla de login. Gestiona les accions de login i navegació cap al registre.
 * Fa el login en un SwingWorker per no bloquejar la UI mentre consulta la base de dades.
 */
public class LoginController implements ActionListener {
    private AuthController authController;
    private LoginView view;
    private UserManager userManager;
    private SpaceManager spaceManager;
    private SessionManager sessionManager;

    /**
     * Crea el controller de login amb totes les dependencias necessaries.
     * @param view vista del formulari de login
     * @param userManager manager per validar les credencials
     * @param sessionManager manager per guardar la sessio activa
     * @param spaceManager manager de places (necessari per inicialitzar el dashboard)
     * @param authController controller principal per navegar entre pantalles
     */
    public LoginController(LoginView view, UserManager userManager, SessionManager sessionManager, SpaceManager spaceManager, AuthController authController) {
        this.view = view;
        this.userManager = userManager;
        this.spaceManager = spaceManager;
        this.sessionManager = sessionManager;
        this.authController = authController;
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getActionCommand().equals(LoginView.LOGIN_COMMAND)) {
            loginUser();
        } else if (event.getActionCommand().equals(LoginView.GO_TO_REGISTER_COMMAND)) {
            goToRegister();
        }
    }

    private void loginUser() {
        String username = view.getUsername();
        String password = view.getPassword();

        // comprobamos que los campos no estan vacios
        if (username.isEmpty() || password.isEmpty()) {
            view.showError(Notification.EMPTY_FIELDS);
            return;
        }

        // fem el login en un thread separat per no bloquejar la UI mientras consulta la bbdd
        new SwingWorker<UserManager.LoginResult, Void>() {
            @Override
            protected UserManager.LoginResult doInBackground() throws Exception {
                try {
                    return userManager.login(username, password);
                } catch (Exception e) {
                    e.printStackTrace();
                    return null;
                }
            }

            @Override
            protected void done() {
                try {
                    UserManager.LoginResult result = get();

                    if (result == null) {
                        JOptionPane.showMessageDialog(view, "Usuari o contrasenya incorrecta", "Error de login", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    JOptionPane.showMessageDialog(view, "Login correcte!", "Exit", JOptionPane.INFORMATION_MESSAGE);

                    sessionManager.login(result.getUser());
                    NotificationController notificationController =
                            new NotificationController(authController.getNotificationManager());
                    notificationController.checkPendingNotifications(result.getUser().getId());

                    if (result.isAdmin()) {
                        authController.showAdminDashboard();
                    } else {
                        authController.showUserDashboard();
                    }

                    view.closeView();

                } catch (Exception e) {
                    JOptionPane.showMessageDialog(view, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    private void goToRegister() {
        authController.showRegister();
        view.closeView();
    }

}
