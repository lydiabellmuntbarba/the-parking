package persistence.impl;

import persistence.interfaces.ISpaceDAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementació del ISpaceDAO que accedeix a la taula parking_spot de la base de dades via JDBC.
 */
public class SpaceDAO implements ISpaceDAO {

    private JDBCConnector jdbcConnector;

    /**
     * Crea el DAO de places amb el connector JDBC.
     * @param connector connector per obtenir connexions a la base de dades
     */
    public SpaceDAO(JDBCConnector connector) {
        this.jdbcConnector = connector;
    }

    /**
     * Afegeix les dades d'una plaça d'aparcament a la base de dades
     * @param numberSpot numero de la plaça d'aparcament
     * @param floor numero del pis on es troba la plaça
     * @param type tipus de vehicle que admet la plaça
     * @param reserved {@code true} si està reservada, sino {@code false}
     * @param available {@code true} si està lliure, sino {@code false}
     * @param plate matrícula del vehicle pel qual està reservada (en cas de que {@code reserved == true}
     * @return {@code true} si s'ha emmagatzemat sense problemes, {@code false} altrament
     * @throws SQLException
     */
    @Override
    public boolean addParkingSlot(int numberSpot, int floor, String type, boolean reserved, boolean available, String plate) throws SQLException {

        String sql = "INSERT INTO parking_spot (numberSpot, floor, type, reserved, available, plate) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement text = connection.prepareStatement(sql)) {
            text.setInt(1, numberSpot);
            text.setInt(2, floor);
            text.setString(3, type);
            text.setBoolean(4, reserved);
            text.setBoolean(5, available);
            text.setString(6, plate);
            return text.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Troba la plaça que ocupa un vehicle concret
     * @param plate matrícula del vehicle a comprovar
     * @return numero de la plaça ocupada pel vehicle amb matrícula {@code plate} (Retorna {@code -1} si no ocupa cap plaça)
     */
    @Override
    public int findByLicensePlate(String plate) {
        String sql = "SELECT numberSpot FROM parking_spot WHERE plate = ? AND available = false";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, plate);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getInt("numberSpot");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Actualitza la matrícula del vehicle associat a una plaça concreta
     * @param numberSpot numero de la plaça a actualitzar
     * @param plate nova matrícula associada a la plaça
     * @return {@code true} si s'ha realitzat la operació correctament, sino {@code false}
     */
    @Override
    public boolean updatePlate(int numberSpot, String plate) {
        String sql = "UPDATE parking_spot SET plate = ? WHERE numberSpot = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, plate);
            statement.setInt(2, numberSpot);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Actualitza l'ID del vehicle associat a una plaça d'aparcament
     * @param numberSpot numero de la plaça a actualitzar
     * @param idVehicle nova ID del vehicle associat a la plaça
     * @return {@code true} si la operació s'ha realitzat correctament, sino {@code false}
     */
    @Override
    public boolean updateVehicle(int numberSpot, Integer idVehicle) {
        String sql = "UPDATE parking_spot SET idVehicle = ? WHERE numberSpot = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (idVehicle == null) {
                statement.setNull(1, Types.INTEGER);
            } else {
                statement.setInt(1, idVehicle);
            }
            statement.setInt(2, numberSpot);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Assigna la disponibilitat d'una plaça
     * @param numberSpot numero de la plaça a modificar
     * @param available {@code true} per marcar la plaça com a lliure, {@code false} per marcar-la com a ocupada
     * @return {@code true} si s'ha realitzat la operació correctament, sino {@code false}
     */
    @Override
    public boolean updateAvailability(int numberSpot, boolean available) {
        String sql = "UPDATE parking_spot SET available = ? WHERE numberSpot = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, available);
            statement.setInt(2, numberSpot);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Actualitza l'estat de reserva d'una plaça
     * @param numberSpot numero de la plaça a modificar
     * @param reserved {@code true} per marcar la plaça com a reservada, {@code false} per marcar-la com a NO reservada
     * @return {@code true} si s'ha realitzat la operació correctament, sino {@code false}
     */
    @Override
    public boolean updateReserved(int numberSpot, boolean reserved) {
        String sql = "UPDATE parking_spot SET reserved = ? WHERE numberSpot = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, reserved);
            statement.setInt(2, numberSpot);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Elimina una plaça de parking de la base de dades
     * @param numberSpot numero de la plaça a eliminar
     * @return {@code true} si s'ha realitzat la operació correctament, sino {@code false}
     */
    @Override
    public boolean deleteParkingSlot(int numberSpot) {
        String sql = "DELETE FROM parking_spot WHERE numberSpot = ?";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, numberSpot);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * @return {@code int} amb el nombre total de plaçes de l'aparcament
     */
    @Override
    public int countTotalSpaces() {
        String sql = "SELECT COUNT(*) FROM parking_spot";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * @return {@code int} amb el nombre de plaçes lliures i NO reservades
     */
    @Override
    public int countAvailableUnreserved() {
        String sql = "SELECT COUNT(*) FROM parking_spot WHERE available = true AND reserved = false";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    /**
     * @return {@code int} amb el nombre de places NO reservades
     */
    @Override
    public int countTotalUnreserved() {
        String sql = "SELECT COUNT(*) FROM parking_spot WHERE reserved = false";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    /**
     * @return El numero de plaça d'una plaça lliure i NO reservada qualsevol (si existeix). En cas de no haver-hi cap,
     * retorna {@code -1}
     */
    @Override
    public int getAnyAvailableUnreservedSpot() {
        // igual que getOneAvailableUnreservedSpot pero sense filtrar per tipus, per al simulador
        String sql = "SELECT numberSpot FROM parking_spot WHERE available = true AND reserved = false LIMIT 1";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getInt("numberSpot");
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    /**
     * Troba una plaça lliure i no reservada per a un tipus concret de vehicle
     * @param type Tipus de vehicle a cercar
     * @return El numero de plaça de la primera plaça lliure i no reservada, i del tipus indicat per {@code type}
     * trobada. Si no n'hi ha cap de lliure i no reservada del tipus indicat, retorna {@code -1}
     */
    @Override
    public int getOneAvailableUnreservedSpot(String type) {
        String sql = "SELECT numberSpot FROM parking_spot WHERE available = true AND reserved = false AND type = ? LIMIT 1";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, type);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getInt("numberSpot");
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    /**
     * Troba una plaça lliure i no reservada per a un tipus concret de vehicle. Filtrant per tipus
     * @param type Tipus de vehicle a cercar
     * @return El numero de plaça de la primera plaça lliure i no reservada, i del tipus indicat per {@code type}
     * trobada. Si no n'hi ha cap de lliure i no reservada del tipus indicat, retorna {@code -1}
     */
    @Override
    public int findAvailableUnreservedByType(String type, int excludeSpot) {
        String sql = "SELECT numberSpot FROM parking_spot WHERE available = true AND reserved = false AND type = ? AND numberSpot != ? LIMIT 1";
        try (Connection connection = jdbcConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, type);
            statement.setInt(2, excludeSpot);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) return rs.getInt("numberSpot");
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    /**
     * @return {@code List<Object[]} amb les dades de totes les places del parking
     */
    @Override
    public List<Object[]> getAllSpacesData() {
        List<Object[]> resultat = new ArrayList<>();
        // COALESCE: si la plaça està ocupada usem el vehicle de parking_spot.idVehicle,
        // si només està reservada usem el vehicle associat a la reserva.
        String sql = """
        SELECT ps.numberSpot, ps.floor, ps.type, ps.available, ps.reserved,
             COALESCE(v.plate, ps.plate) AS plate,
               COALESCE(v.idUser, r.idUser, -1) AS ownerId
        FROM parking_spot ps
            LEFT JOIN vehicle v ON ps.idVehicle = v.idVehicle
            LEFT JOIN reservation r ON ps.numberSpot = r.numberSpot
        ORDER BY ps.numberSpot
        """;
        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Object[] fila = {
                        rs.getInt("numberSpot"),
                        rs.getInt("floor"),
                        rs.getString("type"),
                        rs.getBoolean("available"),
                        rs.getBoolean("reserved"),
                        rs.getString("plate"),
                        rs.getInt("ownerId")
                };
                resultat.add(fila);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resultat;
    }

    /**
     * Retorna les dades d'un plaça de parking a partir del seu numero de plaça
     * @param numberSpot numero de la plaça a consultar
     * @return {@code Object[]} amb les dades de la plaça (si existeix cap plaça amb el numero {@code numberSpot}). Si
     * no existeix cap plaça amb el numero indicat, retorna {@code null}
     */
    @Override
    public Object[] getSpaceDataById(int numberSpot) {
        String sql = "SELECT numberSpot, floor, type, available, reserved, plate FROM parking_spot WHERE numberSpot = ?";
        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, numberSpot);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Object[]{
                        rs.getInt("numberSpot"),
                        rs.getInt("floor"),
                        rs.getString("type"),
                        rs.getBoolean("available"),
                        rs.getBoolean("reserved"),
                        rs.getString("plate")
                };
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Comprova si existeix cap plaça amb un numero de plaça concret
     * @param numberSpot numero de plaça a comprovar
     * @return {@code true} si existeix una plaça amb el numero de plaça {@code numberSpot}, sino retorna {@code false}
     */
    @Override
    public boolean existsSpot(int numberSpot) {
        String sql = "SELECT COUNT(*) FROM parking_spot WHERE numberSpot = ?";
        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, numberSpot);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Actualitza les dades d'una plaça d'aparcament
     * @param numberSpot numero de plaça de la plaça a modificar
     * @param floor nova planta que es vol assignar a la plaça
     * @param type nou tipus de vehicle que es vol assignar a la plaça
     * @return {@code true} si la operació s'ha realitzat correctament, {@code false} altrament
     */
    @Override
    public boolean updateSpaceInfo(int numberSpot, int floor, String type) {
        String sql = "UPDATE parking_spot SET floor = ?, type = ? WHERE numberSpot = ?";
        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, floor);
            stmt.setString(2, type);
            stmt.setInt(3, numberSpot);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Neteja les places de bots al arrancar. Si l'app s'havia tancat de cop amb el simulador actiu, les places queden
     * "ocupades". Amb aquet metode les posem a lliures aora al iniciar
     */
    @Override
    public void clearBotSpaces() {
        String sql = "UPDATE parking_spot SET available = true, plate = NULL WHERE plate LIKE 'BOT-%'";
        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /*
    public boolean releaseSpace(int spaceId) {
        String sql = "UPDATE parking_spot SET available = 1, reserved = 0 WHERE numberSpot = ?";
        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, spaceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public java.util.List<Object[]> getAvailableSpacesByType(String type) {
        java.util.List<Object[]> result = new java.util.ArrayList<>();
        String sql = "SELECT numberSpot, floor, type FROM parking_spot " +
                "WHERE available = true AND reserved = false AND type = ? ORDER BY numberSpot";
        try (Connection conn = jdbcConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, type);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                result.add(new Object[]{
                        rs.getInt("numberSpot"),
                        rs.getInt("floor"),
                        rs.getString("type")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return result;
    }
    */
}