package presentation.admin;

import business.SpaceManager;
import business.ParkingManager;
import business.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/**
 * Controller principal del dashboard d'administrador. Gestiona la taula de places, el grafic
 * d'ocupacio, la gestio de places i el logout de l'admin.
 */
public class AdminController {

    private SpaceManager spaceManager;
    private ParkingManager parkingManager;
    private SessionManager sessionManager;

    private AdminDashboardView adminDashboardView;
    private ChartView chartView;              // es crea quan es necessita, el mantenim per conservar l'historial
    private JDialog dialegChart;              // referencia al dialeg del grafic
    private javax.swing.Timer timerRefrescChart;    // timer de refresc cada 5s mentre el grafic es obert
    private javax.swing.Timer timerRefrescDashboard; // timer per actualitzar la taula de places automaticament

    private JFrame frameAplicacio;


    /**
     * Crea el controller d'admin amb els managers necessaris.
     * @param spaceManager manager de places per les operacions del dashboard
     * @param parkingManager manager de parking per les entrades de vehicles
     * @param sessionManager manager de sessio per el logout
     * @param frameAplicacio frame principal de l'aplicació on es mostra el dashboard
     */
    public AdminController(SpaceManager spaceManager, ParkingManager parkingManager, SessionManager sessionManager, JFrame frameAplicacio) {
        this.spaceManager = spaceManager;
        this.parkingManager = parkingManager;
        this.sessionManager = sessionManager;
        this.frameAplicacio = frameAplicacio;
    }

    /**
     * Mostra el dashboard d'admin, inicialitza la vista i arranca el timer de refresc automatic.
     * @param onLogoutCallback accio a executar quan l'admin faci logout
     */
    public void showAdminDashboard(Runnable onLogoutCallback) {

        if (frameAplicacio == null) {
            // per si de cas no ens han passat el frame, el creem nosaltres
            frameAplicacio = new JFrame("Parking System - Admin");
        }

        frameAplicacio.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frameAplicacio.setSize(1200, 800);
        frameAplicacio.setMinimumSize(new Dimension(900, 600));

        adminDashboardView = new AdminDashboardView();
        refreshAdminDashboard();
        initListeners(onLogoutCallback);

        frameAplicacio.setContentPane(adminDashboardView);
        frameAplicacio.setLocationRelativeTo(null);
        frameAplicacio.setVisible(true);

        // refresc automatic cada 3s per veure els bots i canvis en temps real
        timerRefrescDashboard = new javax.swing.Timer(3000, e -> refreshAdminDashboard());
        timerRefrescDashboard.start();
    }

    // registrem tots els listeners del dashboard
    private void initListeners(Runnable onLogoutCallback) {
        adminDashboardView.getBotoLogout().addActionListener(e -> handleLogout(onLogoutCallback));
        adminDashboardView.getBotoAfegir().addActionListener(e -> obrirGestioPlaces());
        adminDashboardView.getBotoChart().addActionListener(e -> obrirChart());
        // doble click a una fila obre el detall de la placa
        adminDashboardView.registerRowClickListener(numPlaca -> obrirDetallPlaca(numPlaca));
    }

    private void handleLogout(Runnable callback) {
        // aturem tots els timers abans de tancar
        aturarTimersChart();
        if (timerRefrescDashboard != null) {
            timerRefrescDashboard.stop();
            timerRefrescDashboard = null;
        }
        sessionManager.logout();
        frameAplicacio.dispose();
        if (callback != null) {
            callback.run();
        }
    }

    // obre el dialeg de gestio de places (crear, editar, eliminar)
    private void obrirGestioPlaces() {
        JDialog dialeg = new JDialog(frameAplicacio, "Gestio de Places", true);
        ParkingManagementView vistaGestio = new ParkingManagementView();
        ParkingManagementController ctrl = new ParkingManagementController(spaceManager, vistaGestio);

        // quan es fa un canvi o es prem tornar, tanquem i refresquem
        ctrl.setOnCanviCallback(() -> {
            dialeg.dispose();
            refreshAdminDashboard();
        });

        dialeg.setContentPane(vistaGestio);
        dialeg.setSize(900, 600);
        dialeg.setLocationRelativeTo(frameAplicacio);
        dialeg.setVisible(true);

        // refresquem tambe si es tanca amb la X sense fer res
        refreshAdminDashboard();
    }

    // actualitza les estadistiques i la taula del dashboard
    private void refreshAdminDashboard() {
        List<Object[]> llista = spaceManager.getAllSpaces();
        adminDashboardView.carregarPlaces(llista);

        int total = spaceManager.getTotalSpacesCount();
        int ocupades = spaceManager.getOccupiedSpacesCount();
        int disponibles = spaceManager.getAvailableSpacesCount();

        adminDashboardView.updateStats(total, ocupades, disponibles);
    }

    // obre el detall d'una placa concreta quan l'admin fa doble click
    private void obrirDetallPlaca(int numPlaca) {
        ParkingSpaceDetailController ctrlDetall = new ParkingSpaceDetailController(
            spaceManager, sessionManager, frameAplicacio, numPlaca
        );
        // si es cancela una reserva refresquem per que la taula quedi actualitzada
        ctrlDetall.setOnReservaCancelladaCallback(() -> refreshAdminDashboard());
        ctrlDetall.mostrar();
    }

    /**
     * Obre el grafic d'ocupacio en un dialeg no modal. Si ja esta obert el porta al davant en comptes de crear-ne un de nou.
     */
    public void obrirChart() {
        // si el dialeg ja esta obert, el posem al davant i out
        if (dialegChart != null && dialegChart.isVisible()) {
            dialegChart.toFront();
            dialegChart.requestFocus();
            return;
        }

        if (chartView == null) {
            chartView = new ChartView();
        }

        // actualitzem amb l'ocupacio actual abans de mostrar
        chartView.updateCurrentOccupancy(spaceManager.getOccupiedSpacesCount());

        // creem el dialeg (no modal per poder seguir usant el dashboard)
        dialegChart = new JDialog(frameAplicacio, "Estadistiques d'ocupacio", false);
        dialegChart.add(chartView);
        dialegChart.setSize(820, 380);
        dialegChart.setLocationRelativeTo(frameAplicacio);
        dialegChart.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);

        chartView.startMinuteTimer();

        // timer de refresc cada 5s per actualitzar en temps real
        timerRefrescChart = new javax.swing.Timer(5000, e -> {
            chartView.updateCurrentOccupancy(spaceManager.getOccupiedSpacesCount());
        });
        timerRefrescChart.start();

        // quan l'usuari tanca el dialeg manualment, aturem els timers
        dialegChart.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                aturarTimersChart();
            }
        });

        dialegChart.setVisible(true);
    }

    // atura el timer de refresc i el timer de minuts del grafic
    private void aturarTimersChart() {
        if (timerRefrescChart != null) {
            timerRefrescChart.stop();
            timerRefrescChart = null;
        }
        if (chartView != null) {
            chartView.stopMinuteTimer();
        }
    }

}
