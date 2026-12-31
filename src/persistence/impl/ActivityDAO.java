package persistence.impl;

import persistence.interfaces.IActivityDAO;
import java.sql.*;

/**
 * Implementació del IActivityDAO que registra el historial d'entrades i sortides de vehicles a la bbdd.
 */
public class ActivityDAO implements IActivityDAO {
    private JDBCConnector jdbcConnector;

    /**
     * Crea el DAO d'activitat amb el connector JDBC.
     * @param jdbcConnector connector per obtenir connexions a la base de dades
     */
    public ActivityDAO(JDBCConnector jdbcConnector) {
        this.jdbcConnector = jdbcConnector;
    }

    /**
     * Inserta en persistència un registre d'entrada o sortida d'un vehicle
     * @param accessType tipus d'accés: {@code "ENTRY"} per entrada o {@code "EXIT"} per sortida
     * @param idVehicle id del vehicle que ha entrat o sortit
     * @param numberSpot numero de la plaça associada
     * @return {@code true} Si s'ha pogut emmagatzemar la informació en persistència correctament. {@code false} en
     * cas contrari.
     */
    @Override
    public boolean insertActivity(String accessType, int idVehicle, int numberSpot) {
        String sql = "INSERT INTO activity (accessType, idVehicle, numberSpot) VALUES (?, ?, ?)";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accessType);
            statement.setInt(2, idVehicle);
            statement.setInt(3, numberSpot);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
