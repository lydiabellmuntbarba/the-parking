package persistence.impl;

import persistence.interfaces.INotificationDAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementació del INotificationDAO que accedeix a la taula notification de la base de dades via JDBC.
 */
public class NotificationDAO implements INotificationDAO {
    private JDBCConnector jdbcConnector;

    /**
     * Crea el DAO de notificacions amb el connector JDBC.
     * @param connector connector per obtenir connexions a la base de dades
     */
    public NotificationDAO(JDBCConnector connector) {
        this.jdbcConnector = connector;
    }


    /**
     * Emmagatzema una notificació a la base de dades
     * @param message missatge de la notificació
     * @param notificationType tipus de notificació (per exemple "admin_cancel")
     * @param isRead true si ja s'ha llegit, normalment false al inserir. isRead = false per que l'usuari la vegi al login
     * @param idUser id de l'usuari destinatari
     * @return {@code true} si no hi ha errors, {@code false altrament}
     */
    @Override
    public boolean insertNotification(String message, String notificationType,
                                      boolean isRead, int idUser) {
        String sql = "INSERT INTO notification (message, notificationType, isRead, idUser) VALUES (?, ?, ?, ?)";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, message);
            statement.setString(2, notificationType);
            statement.setBoolean(3, isRead);
            statement.setInt(4, idUser);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    /**
     * Llegeix totes les notificacions no llegides d'un usari de la base de dades
     * @param idUser id de l'usuari
     * @return totes les notificacions que encara no ha vist l'usuari en una {@code List<String>}
     */
    @Override
    public List<String> getUnreadNotifications(int idUser) {
        List<String> notificacions = new ArrayList<>();
        String sql = "SELECT message FROM notification WHERE idUser = ? AND isRead = false";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idUser);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                notificacions.add(rs.getString("message"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return notificacions;
    }

    /**
     * Marca les notificacions d'un usuari com a llegides
     * @param idUser id de l'usuari
     * @return {@code true} si no hi ha errors, {@code false} altrament
     */
    @Override
    public boolean markNotificationsAsRead(int idUser) {
        String sql = "UPDATE notification SET isRead = true WHERE idUser = ? AND isRead = false";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idUser);
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    //

    /**
     * Esborrem totes les notificacions d'un usuari quan s'elimina el compte
     * @param idUser id de l'usuari
     * @return {@code true} si no hi ha errors, {@code false} altrament.
     */
    @Override
    public boolean deleteNotificationsByUser(int idUser) {
        String sql = "DELETE FROM notification WHERE idUser = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idUser);
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
