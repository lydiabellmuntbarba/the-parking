package persistence.impl;

import persistence.interfaces.IReservationDAO;
import java.sql.*;

/**
 * Implementació del IReservationDAO que accedeix a la taula reservation de la base de dades via JDBC.
 */
public class ReservationDAO implements IReservationDAO {
    private JDBCConnector jdbcConnector;

    /**
     * Crea el DAO de reserves amb el connector JDBC.
     * @param connector connector per obtenir connexions a la base de dades
     */
    public ReservationDAO(JDBCConnector connector) {
        this.jdbcConnector = connector;
    }

    /**
     * Afegeix una reserva a la base de dades.
     * @param idVehicle id del vehicle reservat
     * @param idUser id de l'usuari que fa la reserva
     * @param numberSpot numero de la plaça reservada
     * @return {@code true} si no hi ha errors, {@code false} altrament
     */
    @Override
    public boolean addReservation(int idVehicle, int idUser, int numberSpot) {
        String sql = "INSERT INTO reservation (idVehicle, idUser, numberSpot) VALUES (?, ?, ?)";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement text = connection.prepareStatement(sql)) {
            text.setInt(1, idVehicle);
            text.setInt(2, idUser);
            text.setInt(3, numberSpot);
            return text.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Elimina les reserves d'un usuari
     * @param idUser id de l'usuari
     * @return {@code true} si no hi ha errors, {@code false} altrament
     */
    @Override
    public boolean deleteReservationByUser(int idUser) {
        String sql = "DELETE FROM reservation WHERE idUser = ?";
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
     * Retorna el numero de la plaça reservada per l'usuari identificat per {@code idUser}
     * @param idUser id de l'usuari
     * @return El numero de la plaça reservada per l'usuari. En cas de no tenir cap plaça reservada l'usuari, retorna
     * {@code -1}
     */
    @Override
    public int getReservedSpotByUser(int idUser) {
        String sql = "SELECT numberSpot FROM reservation WHERE idUser = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idUser);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getInt("numberSpot");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Comprova si un usuari té alguna plaça reservada
     * @param idUser id de l'usuari
     * @return {@code true} en cas de tenir alguna plaça reservada, {@code false} altrament
     */
    @Override
    public boolean hasReservationForUser(int idUser) {
        return getReservedSpotByUser(idUser) != -1;
    }

    /**
     * Comprova si una plaça d'aparcament està reservada
     * @param numberSpot numero de la plaça a comprovar
     * @return {@code true} si la plaça està reservada, {@code false} altrament
     */
    @Override
    public boolean hasReservationForSpot(int numberSpot) {
        String sql = "SELECT 1 FROM reservation WHERE numberSpot = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, numberSpot);
            return statement.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Retorna el numero de plaça reservada per a un vehicle concret
     * @param idVehicle id del vehicle a comprovar
     * @return El numero de la plaça reservada, {@code -1} en cas que no hi hagi cap plaça reservada associada al
     * vehicle especificat.
     */
    @Override
    public int getReservedSpotByVehicle(int idVehicle) {
        String sql = "SELECT numberSpot FROM reservation WHERE idVehicle = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idVehicle);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getInt("numberSpot");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Retorna l'ID del vehicle associat a una plaça reservada
     * @param numberSpot numero de la plaça a consultar
     * @return L'ID del vehicle associat a la plaça (en cas d'estar reservada). Retorna {@code -1} si la plaça no
     * està reservada per cap vehicle
     */
    @Override
    public int getVehicleIdByReservedSpot(int numberSpot) {
        String sql = "SELECT idVehicle FROM reservation WHERE numberSpot = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, numberSpot);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getInt("idVehicle");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Retorna l'ID de l'usuari associat a una plaça reservada concreta
     * @param numberSpot numero de la plaça a consultar
     * @return L'ID de l'usuari associat (en cas que la plaça estigui reservada). Retorna {@code -1} si no ho està.
     */
    @Override
    public int getUserByReservedSpot(int numberSpot) {
        String sql = "SELECT idUser FROM reservation WHERE numberSpot = ?";
        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, numberSpot);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("idUser");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /*
    public boolean hasReservation(int userId, int vehicleId) {
        String sql = "SELECT * FROM reservation WHERE idUser = ? AND idVehicle = ?";

        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, vehicleId);

            ResultSet rs = stmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
    */

    /**
     * Elimina una reserva a partir d'un usuari i numero de plaça
     * @param userId id de l'usuari
     * @param spaceId numero de la plaça
     * @return {@code true} si s'ha eliminat correctament, {@code false} altrament
     */
    @Override
    public boolean deleteReservation(int userId, int spaceId) {
        String sql = "DELETE FROM reservation WHERE idUser = ? AND numberSpot = ?";
        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, spaceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Retorna les reserves d'un usuari concret
     * @param userId id de l'usuari a consultar
     * @return {@code List<Reservation>} amb les reserves de l'usuari
     */
    @Override
    public java.util.List<business.entities.Reservation> getReservationsByUserId(int userId) {
        java.util.List<business.entities.Reservation> result = new java.util.ArrayList<>();
        String sql = "SELECT idVehicle, idUser, numberSpot FROM reservation WHERE idUser = ?";
        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                result.add(new business.entities.Reservation(
                        rs.getInt("idVehicle"),
                        rs.getInt("idUser"),
                        rs.getInt("numberSpot")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * Retorna les reserves d'un usuari concret
     * @param userId id de l'usuari a consultar
     * @return {@code List<Reservation>} amb les reserves de l'usuari
     */
    @Override
    public java.util.List<String[]> getReservationsDataByUser(int userId) {
        java.util.List<String[]> result = new java.util.ArrayList<>();
        String sql =
                "SELECT r.numberSpot, ps.floor, ps.type, " +
                        "       COALESCE(v.plate, 'Unknown') AS plate, " +
                        "       DATE_FORMAT(r.reservationDate, '%d/%m/%Y %H:%i') AS reservationDate " +
                        "FROM reservation r " +
                        "JOIN parking_spot ps ON r.numberSpot = ps.numberSpot " +
                        "LEFT JOIN vehicle v ON r.idVehicle = v.idVehicle " +
                        "WHERE r.idUser = ? ORDER BY r.numberSpot";
        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String tipus = rs.getString("type");
                if (tipus == null) {
                    tipus = "-";
                }
                String matricula = rs.getString("plate");
                if (matricula == null) {
                    matricula = "Unknown";
                }
                String data = rs.getString("reservationDate");
                if (data == null) {
                    data = "-";
                }
                result.add(new String[]{
                        String.valueOf(rs.getInt("numberSpot")),
                        "Floor " + rs.getInt("floor"),
                        tipus,
                        matricula,
                        data
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }
}