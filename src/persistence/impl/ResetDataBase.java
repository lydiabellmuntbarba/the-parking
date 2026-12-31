package persistence.impl;

import java.sql.*;

/**
 * Utilitat per reiniciar tota la base de dades a l'estat inicial.
 * Esborra totes les taules i reinicia els auto-increments. Nomes s'usa en proves.
 */
public class ResetDataBase {
    private JDBCConnector jdbcConnector;

    /**
     * Crea la utilitat de reset amb el connector JDBC.
     * @param jdbcConnector connector per obtenir connexions a la base de dades
     */
    public ResetDataBase(JDBCConnector jdbcConnector) {
        this.jdbcConnector = jdbcConnector;
    }

    /**
     * Esborra totes les dades de totes les taules i reinicia els counters auto-increment.
     */
    public void resetDatabase() {
        try (Connection connection = jdbcConnector.getConnection()) {
            connection.prepareStatement("DELETE FROM activity").executeUpdate();
            connection.prepareStatement("DELETE FROM reservation").executeUpdate();
            connection.prepareStatement("DELETE FROM notification").executeUpdate();
            connection.prepareStatement("DELETE FROM vehicle").executeUpdate();
            connection.prepareStatement("DELETE FROM parking_spot").executeUpdate();
            connection.prepareStatement("DELETE FROM user").executeUpdate();

            connection.prepareStatement("ALTER TABLE activity AUTO_INCREMENT = 1").executeUpdate();
            connection.prepareStatement("ALTER TABLE reservation AUTO_INCREMENT = 1").executeUpdate();
            connection.prepareStatement("ALTER TABLE notification AUTO_INCREMENT = 1").executeUpdate();
            connection.prepareStatement("ALTER TABLE vehicle AUTO_INCREMENT = 1").executeUpdate();
            connection.prepareStatement("ALTER TABLE user AUTO_INCREMENT = 1").executeUpdate();

            System.out.println("Base de dades reiniciada correctament.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * @return el {@code JDBCConnector} d'aquest {@code ResetDataBase}
     */
    public JDBCConnector getJdbcConnector()       { return jdbcConnector; }

    /**
     * Assigna el connector JDBC d'aquest {@code ResetDataBase}
     * @param j nou {@code JDBCConnector} a assignar
     */
    public void setJdbcConnector(JDBCConnector j) { this.jdbcConnector = j; }
}
