package persistence.impl;

import persistence.interfaces.IVehicleDAO;
import java.sql.*;

/**
 * Implementació del IVehicleDAO que accedeix a la taula vehicle de la base de dades via JDBC.
 */
public class VehicleDAO implements IVehicleDAO {
    private JDBCConnector jdbcConnector;

    /**
     * Crea el DAO de vehicles amb el connector JDBC.
     * @param connector connector per obtenir connexions a la base de dades
     */
    public VehicleDAO(JDBCConnector connector) {
        this.jdbcConnector = connector;
    }

    /**
     * Afegeix un vehicle a la base de dades
     * @param type tipus de vehicle ({@code "CAR"}, {@code "MOTORCYCLE"} o {@code "LARGE_VEHICLE"})
     * @param plate matricula del vehicle
     * @param idUser id de l'usuari propietari
     * @return {@code true} si s'ha emmagatzemat correctament, sino {@code false}
     */
    @Override
    public boolean addVehicle(String type, String plate, int idUser) {
        String sql = "INSERT INTO vehicle (type, plate, idUser) VALUES (?, ?, ?)";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement text = connection.prepareStatement(sql)) {
            text.setString(1, type);
            text.setString(2, plate);
            text.setInt(3, idUser);
            return text.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Comprova si existeix cap vehicle amb la matrícula indicada
     * @param plate matricula a buscar
     * @return {@code true} si existeix un vehicle amb la matrícula {@code plate}, sino retorna {@code false}
     */
    @Override
    public boolean existsVehicleByPlate(String plate) {
        String sql = "SELECT idVehicle FROM vehicle WHERE plate = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, plate);
            return statement.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Retorna la matrícula del vehicle associat a un usuari concret
     * @param idUser id de l'usuari
     * @return Matrícula el vehicle associat a l'usuari indicat (si existeix). Si no existeix cap vehicle associat a
     * l'usuari, retorna {@code null}
     */
    @Override
    public String getPlateByUserId(int idUser) {
        String sql = "SELECT plate FROM vehicle WHERE idUser = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idUser);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getString("plate");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Troba l'ID d'un vehicle donada la seva matrícula
     * @param plate matricula del vehicle
     * @return l'ID del vehicle amb matrícula {@code plate} (si existeix cap vehicle amb tal matrícula). Si no existeix
     * cap vehicle amb la matrícula indicada, retorna {@code -1}
     */
    @Override
    public int getVehicleIdByPlate(String plate) {
        String sql = "SELECT idVehicle FROM vehicle WHERE plate = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, plate);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getInt("idVehicle");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Troba l'usuari associat a un vehicle concret
     * @param plate matricula del vehicle a comprovar
     * @return ID de l'usuari propietari del vehicle amb la matrícula indicada. Si no existeix, retorna {@code -1}
     */
    @Override
    public int getUserIdByPlate(String plate) {
        String sql = "SELECT idUser FROM vehicle WHERE plate = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, plate);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getInt("idUser");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Elimina tots els vehicles d'un usuari
     * @param idUser id de l'usuari
     * @return {@code true} si s'han eliminat correctament els vehicles associats a l'usuari, sino {@code false}
     */
    @Override
    public boolean deleteVehiclesByUser(int idUser) {
        String sql = "DELETE FROM vehicle WHERE idUser = ?";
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
     * Troba, i en cas de no trobar-lo, crea, un vehicle donat el seu tipus, la seva matrícula, i el seu usuari propietari
     * @param plate matricula del vehicle
     * @param userId id de l'usuari propietari
     * @param type tipus de vehicle
     * @return ID del vehicle trobat/creat. Si hi ha cap error, retorna {@code -1}
     */
    @Override
    public int getOrCreateVehicle(String plate, int userId, String type) {
        String sqlSelect = "SELECT idVehicle FROM vehicle WHERE plate = ?";
        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlSelect)) {
            ps.setString(1, plate);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("idVehicle");
        } catch (SQLException e) { e.printStackTrace(); }

        String sqlInsert = "INSERT INTO vehicle (type, plate, idUser) VALUES (?, ?, ?)";
        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlInsert, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, type);
            ps.setString(2, plate);
            ps.setInt(3, userId);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }
}