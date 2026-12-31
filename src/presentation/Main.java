package presentation;

import business.*;
import persistence.impl.ActivityDAO;
import persistence.impl.ConfigDB;
import persistence.impl.ConfigLoader;
import persistence.impl.JDBCConnector;
import persistence.impl.NotificationDAO;
import persistence.impl.ReservationDAO;
import persistence.impl.SpaceDAO;
import persistence.impl.UserDAO;
import persistence.impl.VehicleDAO;
import presentation.auth.AuthController;

import javax.swing.*;

/**
 * Punt d'entrada de l'aplicació The Parking.
 * Inicialitza tots els DAOs, managers i controllers i llança la pantalla de registre/login.
 */
public class Main {

    /**
     * Metode principal que arranca l'aplicació.
     * Carrega la configuració, crea tots els objectes necessaris i mostra la primera pantalla.
     * @param args arguments de la linia de comandes (no s'utilitzen)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {

                // carreguem la configuració de la base de dades
                ConfigDB config = ConfigLoader.loadConfig();
                if (config == null) {
                    System.out.println("Error carregant config.json");
                    return;
                }

                JDBCConnector jdbcConnector = new JDBCConnector(config);

                // creem tots els DAOs, un per cada taula de la base de dades
                UserDAO userDAO = new UserDAO(jdbcConnector);
                VehicleDAO vehicleDAO = new VehicleDAO(jdbcConnector);
                ReservationDAO reservationDAO = new ReservationDAO(jdbcConnector);
                SpaceDAO spaceDAO = new SpaceDAO(jdbcConnector);
                NotificationDAO notificationDAO = new NotificationDAO(jdbcConnector);
                ActivityDAO activityDAO = new ActivityDAO(jdbcConnector);

                // creem els managers de la capa de negoci
                SessionManager sessionManager = new SessionManager();
                UserManager userManager = new UserManager(userDAO, vehicleDAO, reservationDAO, notificationDAO, config.getAdminPassword());
                ParkingManager parkingManager = new ParkingManager(vehicleDAO, spaceDAO, reservationDAO, activityDAO);
                SpaceManager spaceManager = new SpaceManager(spaceDAO, reservationDAO, notificationDAO, userDAO, vehicleDAO, activityDAO);
                ReservationManager reservationManager = new ReservationManager(reservationDAO, spaceDAO, vehicleDAO);
                NotificationManager notificationManager = new NotificationManager(notificationDAO);
                RegisterManager registerManager = new RegisterManager();

                // el simulador de transit, no l'arranquem aqui
                // l'usuari l'arranca i el para desde el dashboard
                TrafficSimulator trafficSimulator = new TrafficSimulator(spaceDAO, config.getSimulatedVehicleDelay());

                // conectem tot al controlador principal
                AuthController authController = new AuthController();
                authController.setUserManager(userManager);
                authController.setSessionManager(sessionManager);
                authController.setSpaceManager(spaceManager);
                authController.setParkingManager(parkingManager);
                authController.setReservationManager(reservationManager);
                authController.setNotificationManager(notificationManager);
                authController.setRegisterManager(registerManager);
                authController.setTrafficSimulator(trafficSimulator);

                // si l'app s'havia tancat amb el simulador actiu, netegem les places de bots
                spaceManager.alliberarBotsAlIniciar();

                authController.showRegister();
            }
        });
    }
}
