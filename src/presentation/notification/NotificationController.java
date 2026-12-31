package presentation.notification;

import business.NotificationManager;

import javax.swing.*;
import java.util.List;

/**
 * Controller que comproba i mostra les notificacions pendents d'un usuari just despres del login.
 * Si hi ha notificacions no llegides les mostra en un JOptionPane i les marca com a llegides.
 */
public class NotificationController {

    private NotificationManager notificationManager;

    /**
     * Crea el controller de notificacions amb el manager indicat.
     * @param notificationManager manager per obtenir i marcar notificacions
     */
    public NotificationController(NotificationManager notificationManager) {
        this.notificationManager = notificationManager;
    }

    /**
     * Comproba si hi ha notificacions pendents per l'usuari i les mostra. Si no n'hi ha cap no fa res.
     * Un cop mostrades les marca com a llegides per que no es tornin a mostrar al proper login.
     * @param idUser id de l'usuari que acaba de fer login
     */
    public void checkPendingNotifications(int idUser) {

        List<String> notifications = notificationManager.getUnreadNotifications(idUser);

        if (notifications.isEmpty()) {
            return;
        }

        StringBuilder message = new StringBuilder();
        for (String n : notifications) {
            message.append(n).append("\n\n");
        }

        JOptionPane.showMessageDialog(
                null,
                message.toString(),
                "Notifications",
                JOptionPane.INFORMATION_MESSAGE
        );

        // marquem com a llegides perque no surtin mes
        notificationManager.markNotificationsAsRead(idUser);
    }
}