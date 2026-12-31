package business;

import persistence.interfaces.INotificationDAO;
import java.util.List;

/**
 * Gestiona les notificacions pendents d'un usuari.
 * S'usa principalment per avisar l'usuari quan l'admin li ha cancelat una reserva.
 */
public class NotificationManager {

    private INotificationDAO notificationDAO;

    /**
     * Crea el manager de notificacions amb el DAO corresponent.
     * @param notificationDAO DAO per accedir a la taula de notificacions
     */
    public NotificationManager(INotificationDAO notificationDAO) {
        this.notificationDAO = notificationDAO;
    }

    /**
     * Retorna les notificacions que encara no ha vist l'usuari.
     * @param idUser id de l'usuari del qual volem les notificacions
     * @return llista de missatges pendents, buida si no n'hi ha cap
     */
    public List<String> getUnreadNotifications(int idUser) {
        return notificationDAO.getUnreadNotifications(idUser);
    }

    /**
     * Marca com a llegides totes les notificacions d'un usuari. S'ha de cridar despres de mostrar-les
     * per que no es tornin a mostrar al proper login.
     * @param idUser id de l'usuari
     * @return true si s'ha fet correctament
     */
    public boolean markNotificationsAsRead(int idUser) {
        return notificationDAO.markNotificationsAsRead(idUser);
    }
}
