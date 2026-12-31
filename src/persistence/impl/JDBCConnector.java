package persistence.impl;

import java.sql.*;

/**
 * Gestiona la connexió a la base de dades MySQL via JDBC.
 * Utilitza les dades del ConfigDB per construir la URL de connexió.
 */
public class JDBCConnector {
    private ConfigDB config;

    /**
     * Crea el connector JDBC amb la configuracio de la bbdd.
     * @param config configuracio amb host, port, nom, usuari i contrasenya de la bbdd
     */
    public JDBCConnector(ConfigDB config) { this.config = config; }

    /**
     * Obre i retorna una connexió nova a la base de dades.
     * @return Connection activa
     * @throws SQLException si no es pot connectar a la base de dades
     */
    public Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://" +
                config.getDbHost() + ":" +
                config.getDbPort() + "/" +
                config.getDbName() +
                "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&connectTimeout=5000&socketTimeout=5000";
        return DriverManager.getConnection(url, config.getDbUser(), config.getDbPassword());
    }

    //public ConfigDB getConfig()            { return config; }
    //public void setConfig(ConfigDB config) { this.config = config; }
}
