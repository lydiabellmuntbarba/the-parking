package business;

import business.entities.User;

/**
 * Guarda l'usuari que esta loguejat en memoria RAM.
 * Quan es fa logout s'esborra tota la informacio de la sessio.
 */
public class SessionManager {

    private User currentUser;

    /**
     * Guarda l'usuari a la sessio activa (login).
     * @param user usuari que acaba de fer login
     */
    public void login(User user) {
        this.currentUser = user;
    }

    /**
     * Tanca la sessio i esborra l'usuari de memoria.
     */
    public void logout() {
        this.currentUser = null;
    }

    /*
    public User getCurrentUser() {
        return currentUser;
    }
    */

    /**
     * Indica si l'usuari actual es administrador.
     * @return true si l'usuari loguejat te rol "admin"
     */
    public boolean isAdmin() {
        return currentUser != null && "admin".equalsIgnoreCase(currentUser.getRole());
    }

    /**
     * Retorna l'id de l'usuari actual sense que els controllers necessitin accedir a l'entitat User.
     * @return id de l'usuari loguejat, o -1 si no hi ha cap sessio activa
     */
    public int getCurrentUserId() {
        if (currentUser == null) {
            return -1;
        }
        return currentUser.getId();
    }

    /**
     * Retorna el nom de l'usuari de la sessio activa.
     * @return nom d'usuari, o null si no hi ha sessio
     */
    public String getCurrentUsername() {
        if (currentUser == null) {
            return null;
        }
        return currentUser.getUsername();
    }
}
