package persistence.interfaces;
import java.util.List;

/**
 * Interficie DAO per les notificacions que l'admin envia als usuaris.
 */
public interface INotificationDAO {

    /**
     * Insereix una nova notificació per un usuari.
     * @param message missatge de la notificació
     * @param notificationType tipus de notificació (per exemple "admin_cancel")
     * @param isRead true si ja s'ha llegit, normalment false al inserir
     * @param idUser id de l'usuari destinatari
     * @return true si s'ha inserit correctament
     */
    boolean insertNotification(String message, String notificationType, boolean isRead, int idUser);

    /**
     * Retorna els missatges de notificació que l'usuari encara no ha llegit.
     * @param idUser id de l'usuari
     * @return llista de missatges pendents
     */
    List<String> getUnreadNotifications(int idUser);

    /**
     * Marca com a llegides totes les notificacions no llegides d'un usuari.
     * @param idUser id de l'usuari
     * @return true si s'ha actualitzat correctament
     */
    boolean markNotificationsAsRead(int idUser);

    /**
     * Elimina totes les notificacions d'un usuari. S'usa quan s'elimina el compte.
     * @param idUser id de l'usuari
     * @return true si s'ha eliminat correctament
     */
    boolean deleteNotificationsByUser(int idUser);
}
