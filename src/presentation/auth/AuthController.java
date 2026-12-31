package presentation.auth;

import business.NotificationManager;
import business.ParkingManager;
import business.ReservationManager;
import business.RegisterManager;
import business.SessionManager;
import business.SpaceManager;
import business.TrafficSimulator;
import business.UserManager;
import presentation.admin.AdminController;
import presentation.admin.ChartView;
import presentation.user.*;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Controller principal d'autentificació. Gestiona el flux de login, registre, logout
 * i la transició entre el dashboard d'usuari i el d'administrador.
 */
public class AuthController {

    private UserManager userManager;
    private SessionManager sessionManager;
    private SpaceManager spaceManager;
    private ParkingManager parkingManager;
    private ReservationManager reservationManager;
    private NotificationManager notificationManager;
    private RegisterManager registerManager;
    private LoginView loginView;
    private MainView mainView;
    private RegisterView registerView;
    private ChartView chartViewUser;
    private JDialog dialogChartUser;
    private javax.swing.Timer timerRefrescChartUser;
    private javax.swing.Timer timerRefrescDashboardUser;
    private TrafficSimulator trafficSimulator;

    // SETTERS
    /** @param m {@code UserManager} a assignar */
    public void setUserManager(UserManager m) { this.userManager = m; }
    /** @param m {@code SessionManager} a assignar */
    public void setSessionManager(SessionManager m) { this.sessionManager = m; }
    /** @param m {@code SpaceManager} a assignar */
    public void setSpaceManager(SpaceManager m) { this.spaceManager = m; }
    /** @param m {@code ParkingManager} a assignar */
    public void setParkingManager(ParkingManager m) { this.parkingManager = m; }
    /** @param m {@code ReservationManager} a assignar */
    public void setReservationManager(ReservationManager m) { this.reservationManager = m; }
    /** @param m {@code NotificationManager} a assignar */
    public void setNotificationManager(NotificationManager m) { this.notificationManager = m; }
    /** @param m {@code RegisterManager} a assignar */
    public void setRegisterManager(RegisterManager m)        { this.registerManager = m; }
    /** @param ts {@code TrafficSimulator} a assignar */
    public void setTrafficSimulator(TrafficSimulator ts) { this.trafficSimulator = ts; }

    /**
     * @return el {@code NotificationManager} d'aquest controller
     */
    public NotificationManager getNotificationManager() { return notificationManager; }

    /**
     * Mostra la pantalla de registre com a primera pantalla de l'aplicació.
     */
    public void showRegister() {
        registerView = new RegisterView();
        RegisterController registerController = new RegisterController(
                registerView,
                registerManager,
                userManager,
                sessionManager,
                spaceManager,
                this
        );
        registerView.registerController(registerController);
        registerView.setVisible(true);
    }

    /**
     * Mostra la pantalla de login i inicialitza el seu controller.
     */
    public void start() {
        loginView = new LoginView();
        LoginController loginControler = new LoginController(loginView, userManager, sessionManager, spaceManager, this);
        loginView.registerController(loginControler);
        loginView.showView();
    }

    /**
     * Mostra el dashboard de l'usuari regular despres del login. Configura tots els listeners,
     * el simulador de transit, el refresc automatic i el grafic d'ocupacio.
     */
    public void showUserDashboard() {

        mainView = new MainView();

        ReservationController reservationController = new ReservationController(
                reservationManager, spaceManager, sessionManager, mainView
        );

        mainView.setEnterParkingListener(e -> {
            String command = e.getActionCommand();

            // EXIT: el boto de la taula diu "Exit", alliberem la placa directament
            if (command != null && command.startsWith("EXIT_PARKING:")) {
                int row = -1;
                try { row = Integer.parseInt(command.substring("EXIT_PARKING:".length())); } catch (NumberFormatException ignored) {}
                String plate = mainView.getPlateAtRow(row);
                if (plate != null) {
                    String error = spaceManager.releaseOccupiedSpace(plate, sessionManager.getCurrentUserId());
                    if (error == null) {
                        JOptionPane.showMessageDialog(mainView, "Vehicle " + plate + " has exited the parking successfully.");
                    } else {
                        JOptionPane.showMessageDialog(mainView, error, "Error", JOptionPane.ERROR_MESSAGE);
                    }
                    refrescarPlaces();
                }
                return;
            }

            // ENTER: obrim el dialeg per entrar un vehicle
            int row = -1;
            if (command != null && command.startsWith("ENTER_PARKING:")) {
                try { row = Integer.parseInt(command.substring("ENTER_PARKING:".length())); } catch (NumberFormatException ignored) {}
            }

            IntroduceVehicle introduceVehicle = new IntroduceVehicle(null);

            ParkingController parkingController =
                new ParkingController(parkingManager, sessionManager, introduceVehicle,
                    () -> refrescarPlaces());

            introduceVehicle.registerController(parkingController);
            introduceVehicle.showView();
        });

        refrescarPlaces();
        reservationController.refreshReserves();

        // LOGOUT
        mainView.getBotoLogout().addActionListener(e -> {
            handleLogout();
        });

        // DELETE ACCOUNT
        mainView.getBotoDeleteAccount().addActionListener(e -> {

            int confirm = JOptionPane.showConfirmDialog(
                    mainView,
                    "Are you sure you want to delete your account?",
                    "Confirm delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                int idUser = sessionManager.getCurrentUserId();
                boolean deleted = userManager.deleteAccount(idUser);

                if (deleted) {
                    JOptionPane.showMessageDialog(mainView, "Account deleted successfully");
                    sessionManager.logout();
                    mainView.dispose();
                    start();

                } else {
                    JOptionPane.showMessageDialog(mainView, "Error deleting account");
                }
            }
        });

        // ExitView: sortida manual escrivint la matricula
        ExitController exitController = new ExitController(
            mainView.getExitView(),
            spaceManager,
            sessionManager,
            () -> refrescarPlaces()
        );
        mainView.getExitView().registerController(exitController);

        // Grafic d'ocupacio (US 16 - accessible per a tots els usuaris)
        mainView.getBotoChart().addActionListener(e -> handleViewChartUser());

        // boto per arrancar/aturar la simulacio de transit
        if (trafficSimulator != null) {
            // actualitzem el text del boto segons si ja esta en marxa o no
            if (trafficSimulator.isRunning()) {
                mainView.getBotoTraffic().setText("Stop Traffic Simulation");
            }
            mainView.getBotoTraffic().addActionListener(e -> toggleSimulacio());

            // registrem com a observer: quan el simulador actua, actualitzem la taula i el grafic
            // IMPORTANT: el simulador corre en un thread separat, per aixo usem invokeLater
            // per fer els canvis de UI des de l'EDT (Event Dispatch Thread)
            trafficSimulator.addObserver(() -> {
                SwingUtilities.invokeLater(() -> {
                    refrescarPlaces();
                    if (chartViewUser != null) {
                        chartViewUser.updateCurrentOccupancy(spaceManager.getOccupiedSpacesCount());
                    }
                });
            });
        }

        // refresc cada 3 segons per si l'admin fa canvis o entra algun vehicle
        // sense aquest timer l'usuari hauria de sortir i entrar para veure els canvis
        timerRefrescDashboardUser = new javax.swing.Timer(3000, e -> {
            refrescarPlaces();
            reservationController.refreshReserves();
        });
        timerRefrescDashboardUser.start();

        mainView.setVisible(true);
    }


    // refresca la taula de places I les stats de dalt
    private void refrescarPlaces() {
        mainView.carregarPlaces(spaceManager.getAllSpaces(), sessionManager.getCurrentUserId());
        mainView.updateStats(
            spaceManager.getTotalSpacesCount(),
            spaceManager.getOccupiedSpacesCount(),
            spaceManager.getAvailableSpacesCount()
        );
    }

    // arranca o atura el simulador i canvia el text del boto
    private void toggleSimulacio() {
        if (trafficSimulator.isRunning()) {
            trafficSimulator.stop();
            mainView.getBotoTraffic().setText("Start Traffic Simulation");
        } else {
            trafficSimulator.start();
            mainView.getBotoTraffic().setText("Stop Traffic Simulation");
        }
    }

    private void handleViewChartUser() {
        // si el dialeg ja esta obert el portem al davant, no en creem un de nou
        if (dialogChartUser != null && dialogChartUser.isVisible()) {
            dialogChartUser.toFront();
            dialogChartUser.requestFocus();
            return;
        }

        // creem el ChartView si no existia (el conservem entre obertures per mantenir l'historial)
        if (chartViewUser == null) {
            chartViewUser = new ChartView();
        }

        // actualitzem l'ocupacio actual just abans de mostrar el grafic
        chartViewUser.updateCurrentOccupancy(spaceManager.getOccupiedSpacesCount());

        // creem el dialeg (no modal, l'usuari pot seguir navegant el dashboard)
        dialogChartUser = new JDialog(mainView, "Estadistiques d'ocupacio", false);
        dialogChartUser.add(chartViewUser);
        dialogChartUser.setSize(820, 380);
        dialogChartUser.setLocationRelativeTo(mainView);
        dialogChartUser.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);

        // startMinuteTimer ja atura l'anterior intern si n'hi havia
        chartViewUser.startMinuteTimer();

        // timer de refresc cada 5s per tenir la barra "ara" actualitzada
        timerRefrescChartUser = new javax.swing.Timer(5000, ev -> {
            chartViewUser.updateCurrentOccupancy(spaceManager.getOccupiedSpacesCount());
        });
        timerRefrescChartUser.start();

        // quan l'usuari tanca el dialeg manualment, aturem els timers
        dialogChartUser.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                aturarTimersChartUser();
            }
        });

        dialogChartUser.setVisible(true);
    }

    // atura el timer de refresc i el timer de minuts del grafic de l'usuari
    private void aturarTimersChartUser() {
        if (timerRefrescChartUser != null) {
            timerRefrescChartUser.stop();
            timerRefrescChartUser = null;
        }
        if (chartViewUser != null) {
            chartViewUser.stopMinuteTimer();
        }
    }

    /**
     * Mostra el dashboard d'administrador sense callback de logout.
     */
    public void showAdminDashboard() { showAdminDashboard(null); }

    /**
     * Mostra el dashboard d'administrador. Si es passa un callback s'executa al fer logout,
     * sino per defecte torna a la pantalla de login.
     * @param onLogoutCallback acció a executar quan l'admin faci logout, pot ser null
     */
    public void showAdminDashboard(Runnable onLogoutCallback) {

        JFrame frame = new JFrame("Parking System - Admin");
        //Inicialitzem el controller per que gestioni el frame
        AdminController adminController = new AdminController(spaceManager, parkingManager, sessionManager, frame);

        // Decidim què fer quan l'admin faci logout
        if (onLogoutCallback != null) {
            // Li passem el callback personalitzat que ens han donat
            adminController.showAdminDashboard(onLogoutCallback);
        } else {
            // No ens han donat res, per defecte tornem a la pantalla de login
            adminController.showAdminDashboard(this::start);
        }

    }


    /**
     * Gestiona el logout de l'usuari: atura tots els timers, neteja la sessio i torna al login.
     */
    public void handleLogout() {
        if (timerRefrescDashboardUser != null) {
            timerRefrescDashboardUser.stop();
            timerRefrescDashboardUser = null;
        }
        aturarTimersChartUser();

        // reset del grafic per que el proper login comenci amb l'historial net
        chartViewUser   = null;
        dialogChartUser = null;

        // traiem l'observer per que no quedi apuntant a la mainView antiga
        if (trafficSimulator != null) {
            trafficSimulator.clearObservers();
        }

        sessionManager.logout();
        if (mainView != null) { mainView.dispose(); mainView = null; }
        start();
    }
}
