package persistence.impl;

import business.entities.User;
import persistence.interfaces.IUserDAO;
import java.sql.*;

/**
 * Implementació del IUserDAO que accedeix a la taula user de la base de dades via JDBC.
 */
public class UserDAO implements IUserDAO {
    private JDBCConnector jdbcConnector;

    /**
     * Crea el DAO d'usuaris amb el connector JDBC.
     * @param connector connector per obtenir connexions a la base de dades
     */
    public UserDAO(JDBCConnector connector) {
        this.jdbcConnector = connector;
    }

    /**
     * Afegeix un usuari a la base de dades
     * @param password contrasenya de l'usuari
     * @param role rol de l'usuari ("user")
     * @param state estat del compte (true = actiu)
     * @param name nom d'usuari
     * @param email correu electronic
     * @return {@code true} si s'ha afegit correctament l'usuari, sino {@code false}
     * @throws SQLException si hi ha un error amb la base de dades
     */
    @Override
    public boolean addUser(String password, String role, boolean state,
                           String name, String email) throws SQLException {
        String sql = "INSERT INTO user (password, role, state, name, email) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, password);
            statement.setString(2, role);
            statement.setBoolean(3, state);
            statement.setString(4, name);
            statement.setString(5, email);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Retorna l'ID corresponent a un usuari a partir del seu nom
     * @param name nom d'usuari
     * @return ID de l'usuari, si existeix cap usuari amb el nom {@code name}, si no n'hi ha cap, retorna {@code -1}
     */
    @Override
    public int getUserIdByName(String name) {
        String sql = "SELECT idUser FROM user WHERE name = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getInt("idUser");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Troba el rol d'un usuari donat el seu nom
     * @param name nom de l'usuari a cercar
     * @return {@code "admin"} si l'usuari és ADMIN, o {@code "user} si l'usuari és un usuari normal
     */
    @Override
    public String getRoleUser(String name) {
        String sql = "SELECT role FROM user WHERE name = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getString("role");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Comprova si exiteix cap usuari registrat a la base de dades amb les credencials proporcionades
     * @param credential nom d'usuari o email
     * @param password contrasenya de l'usuari
     * @return l'ID de l'usuari (si s'ha trobat coincidencia a la base de dades), o {@code -1} en el cas de que no
     * existeixi cap usuari registrat amb les credencials indicades
     */
    @Override
    public int validateLogin(String credential, String password) {
        // Acepta nombre de usuario O email
        String sql = "SELECT idUser FROM user WHERE (name = ? OR email = ?) AND password = ? AND state = true";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, credential);
            statement.setString(2, credential);
            statement.setString(3, password);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getInt("idUser");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Troba les dades d'un usuari a partir del seu ID
     * @param idUser id de l'usuari a cercar
     * @return {@code User} amb les dades de l'usuari amb ID {@code idUser}. Si no es troba cap usuari amb l'ID indicat,
     * retorna {@code null}
     */
    public User getUserById(int idUser) {
        String sql = "SELECT idUser, name, email, role FROM user WHERE idUser = ?";
        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUser);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                User user = new User(
                        rs.getInt("idUser"),
                        rs.getString("name"),
                        rs.getString("email"),
                        null
                );
                user.setRole(rs.getString("role"));
                return user;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Elimina un usuari de la base de dades
     * @param idUser id de l'usuari a eliminar
     * @return {@code true} si s'ha eliminat correctament, sino {@code false}
     */
    @Override
    public boolean deleteUser(int idUser) {
        // Llamar antes: deleteVehiclesByUser(idUser) y deleteReservationByUser(idUser)
        String sql = "DELETE FROM user WHERE idUser = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idUser);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Comprova si existeix cap usuari amb el nom i correu electrònic proporcionats
     * @param name nom d'usuari
     * @param email correu electronic
     * @return {@code true} si s'ha trobat cap usuari amb el nom i correu indicats, sino {@code false}
     */
    public boolean existsUser(String name, String email) {
        String sql = "SELECT idUser FROM user WHERE name = ? OR email = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, email);
            return statement.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Busquem el nom d'un usuari per id, per mostrar a la vista de detall
     * @param idUser id de l'usuari
     * @return El nom de l'usuari amb ID {@code idUser}. Si no existeix l'usuari amb l'ID indicat, retorna {@code null}
     */
    @Override
    public String getUserNameById(int idUser) {
        String sql = "SELECT name FROM user WHERE idUser = ?";
        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUser);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getString("name");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
