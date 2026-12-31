package business;

import business.entities.User;
import persistence.interfaces.INotificationDAO;
import persistence.interfaces.IReservationDAO;
import persistence.interfaces.IUserDAO;
import persistence.interfaces.IVehicleDAO;


/**
 * Gestiona les operacions relacionades amb els usuaris: login, registre i eliminació de compte.
 * Tambe s'encarrega de validar les credencials de l'administrador contra el config.json.
 */
public class UserManager {

    private final IUserDAO userDAO;
    private final IVehicleDAO vehicleDAO;
    private final IReservationDAO reservationDAO;
    private final INotificationDAO notificationDAO;
    private final String adminPassword; // ve del config.json


    /**
     * Crea el manager d'usuaris amb tots els DAOs necessaris.
     * @param userDAO DAO per les operacions d'usuari
     * @param vehicleDAO DAO per els vehicles
     * @param reservationDAO DAO per les reserves
     * @param notificationDAO DAO per les notificacions
     * @param adminPassword contrasenya de l'administrador llegida del config.json
     */
    public UserManager(IUserDAO userDAO, IVehicleDAO vehicleDAO, IReservationDAO reservationDAO,
                       INotificationDAO notificationDAO, String adminPassword) {
        this.userDAO = userDAO;
        this.vehicleDAO = vehicleDAO;
        this.reservationDAO = reservationDAO;
        this.notificationDAO = notificationDAO;
        this.adminPassword = adminPassword;
    }


    /**
     * Comproba si una contrasenya compleix els requisits: minim 8 caracters, una majuscula, una minuscula i un numero.
     * @param password contrasenya a validar
     * @return true si la contrasenya es valida
     */
    public boolean validatePassword(String password) {
        if (password == null || password.length() < 8) return false;

        boolean hasUpper  = false;
        boolean hasLower  = false;
        boolean hasDigit  = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            if (Character.isLowerCase(c)) hasLower = true;
            if (Character.isDigit(c))     hasDigit = true;
        }

        return hasUpper && hasLower && hasDigit;
    }


    /**
     * Fa el login d'un usuari o de l'admin. Si el credential es "admin" comproba contra el config.json,
     * si no busca a la base de dades per nom o email.
     * @param credential nom d'usuari o email (o "admin" per l'administrador)
     * @param password contrasenya introduida
     * @return LoginResult amb l'usuari i el rol si les credencials son correctes, null si no ho son
     */
    public LoginResult login(String credential, String password) {

        if ("admin".equalsIgnoreCase(credential)) {

            if (adminPassword != null && adminPassword.equals(password)) {

                User adminUser = new User(-1, "admin", "", "");
                adminUser.setRole("admin");
                return new LoginResult(-1, "admin", adminUser);
            }
            return null;
        }

        int idUser = userDAO.validateLogin(credential, password);
        if (idUser == -1) return null;

        String role = userDAO.getRoleUser(credential);

        User user = userDAO.getUserById(idUser);

        // per si de cas el rol es null, posem "user" per defecte
        if (role == null) {
            role = "user";
        }
        return new LoginResult(idUser, role, user);
    }


    /**
     * Elimina el compte d'un usuari i tot el que te relacionat (vehicles, reserves, notificacions).
     * S'esborren primer les dades relacionades per no trencar les foreign keys de la bbdd.
     * @param idUser id de l'usuari a eliminar
     * @return true si s'ha eliminat correctament
     */
    public boolean deleteAccount(int idUser) {
        notificationDAO.deleteNotificationsByUser(idUser);
        reservationDAO.deleteReservationByUser(idUser);
        vehicleDAO.deleteVehiclesByUser(idUser);
        boolean deleted = userDAO.deleteUser(idUser);
        return deleted;
    }



    /**
     * Registra un usuari nou a la base de dades. Comproba la contrasenya antes d'insertar.
     * @param name nom d'usuari
     * @param email correu electronic
     * @param password contrasenya (sense encriptar, tal com ve del formulari)
     * @return true si s'ha registrat correctament
     */
    public boolean register(String name, String email, String password) {
        if (!validatePassword(password)) return false;

        if (existsUser(name, email)) return false;

        try {
            return userDAO.addUser(password, "user", true, name, email);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    /**
     * Comprova si ja existeix un usuari amb el mateix nom o email per evitar duplicats.
     * @param name nom d'usuari a comprobar
     * @param email email a comprobar
     * @return true si ja existeix algun usuari amb aquell nom o email
     */
    public boolean existsUser(String name, String email) {
        return userDAO.existsUser(name, email);
    }

    /**
     * Classe per tractar les dades del resultat d'una operació de Login
     */
    public static class LoginResult {
        public final int idUser;
        public final String role;
        public final User user;

        /**
         * Constructor. Crea una instància de {@code LoginResult}.
         * @param idUser ID d'usuari que ha fet login
         * @param role Rol de l'usuari que ha fet login
         * @param user Classse {@code User} amb les dades de l'usuari que ha fet login
         */
        public LoginResult(int idUser, String role, User user) {
            this.idUser = idUser;
            this.role   = role;
            this.user   = user;
        }

        /**
         * @return {@code true} si l'usuari associat a aquest {@code LoginResult} és un ADMIN
         */
        public boolean isAdmin() {
            return "admin".equals(role);
        }

        /**
         * @return Classe {@code User} amb les dades de l'usuari associat a aquest {@code LoginResult}
         */
        public User getUser() {
            return user;
        }

    }

}
