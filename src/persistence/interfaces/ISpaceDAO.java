package persistence.interfaces;

import java.sql.SQLException;
import java.util.List;

/**
 * Interficie DAO per les operacions sobre places d'aparcament a la base de dades.
 * Defineix totes les consultes i actualitzacions per la taula parking_spot.
 */
public interface ISpaceDAO {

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
    boolean addParkingSlot(int numberSpot, int floor, String type, boolean reserved, boolean available, String plate) throws SQLException;

    /**
     * Troba la plaça que ocupa un vehicle concret
     * @param plate matrícula del vehicle a comprovar
     * @return numero de la plaça ocupada pel vehicle amb matrícula {@code plate} (Retorna {@code -1} si no ocupa cap plaça)
     */
    int findByLicensePlate(String plate);

    /**
     * Actualitza la matrícula del vehicle associat a una plaça concreta
     * @param numberSpot numero de la plaça a actualitzar
     * @param plate nova matrícula associada a la plaça
     * @return {@code true} si s'ha realitzat la operació correctament, sino {@code false}
     */
    boolean updatePlate(int numberSpot, String plate);

    /**
     * Actualitza l'ID del vehicle associat a una plaça d'aparcament
     * @param numberSpot numero de la plaça a actualitzar
     * @param idVehicle nova ID del vehicle associat a la plaça
     * @return {@code true} si la operació s'ha realitzat correctament, sino {@code false}
     */
    boolean updateVehicle(int numberSpot, Integer idVehicle);

    /**
     * Assigna la disponibilitat d'una plaça
     * @param numberSpot numero de la plaça a modificar
     * @param available {@code true} per marcar la plaça com a lliure, {@code false} per marcar-la com a ocupada
     * @return {@code true} si s'ha realitzat la operació correctament, sino {@code false}
     */
    boolean updateAvailability(int numberSpot, boolean available);

    /**
     * Actualitza l'estat de reserva d'una plaça
     * @param numberSpot numero de la plaça a modificar
     * @param reserved {@code true} per marcar la plaça com a reservada, {@code false} per marcar-la com a NO reservada
     * @return {@code true} si s'ha realitzat la operació correctament, sino {@code false}
     */
    boolean updateReserved(int numberSpot, boolean reserved);

    /**
     * Elimina una plaça de parking de la base de dades
     * @param numberSpot numero de la plaça a eliminar
     * @return {@code true} si s'ha realitzat la operació correctament, sino {@code false}
     */
    boolean deleteParkingSlot(int numberSpot);

    /**
     * @return {@code int} amb el nombre total de plaçes de l'aparcament
     */
    int countTotalSpaces();

    /**
     * @return {@code int} amb el nombre de plaçes lliures i NO reservades
     */
    int countAvailableUnreserved();

    /**
     * @return {@code int} amb el nombre de places NO reservades
     */
    int countTotalUnreserved();

    /**
     * @return El numero de plaça d'una plaça lliure i NO reservada qualsevol (si existeix). En cas de no haver-hi cap,
     * retorna {@code -1}
     */
    int getOneAvailableUnreservedSpot(String type);

    /**
     * Troba una plaça lliure i no reservada per a un tipus concret de vehicle. Per al simulador: qualsevol placa
     * disponible i no reservada, sense filtrar per tipus
     * @param type Tipus de vehicle a cercar
     * @return El numero de plaça de la primera plaça lliure i no reservada, i del tipus indicat per {@code type}
     * trobada. Si no n'hi ha cap de lliure i no reservada del tipus indicat, retorna {@code -1}
     */
    int getAnyAvailableUnreservedSpot();

    /**
     * Troba una plaça lliure i no reservada per a un tipus concret de vehicle. Filtrant per tipus
     * @param type Tipus de vehicle a cercar
     * @return El numero de plaça de la primera plaça lliure i no reservada, i del tipus indicat per {@code type}
     * trobada. Si no n'hi ha cap de lliure i no reservada del tipus indicat, retorna {@code -1}
     */
    int findAvailableUnreservedByType(String type, int excludeSpot);

    // metodes nous per la gestio de places i la vista d'estat

    /**
     * @return {@code List<Object[]} amb les dades de totes les places del parking
     */
    List<Object[]> getAllSpacesData();

    /**
     * Retorna les dades d'un plaça de parking a partir del seu numero de plaça
     * @param numberSpot numero de la plaça a consultar
     * @return {@code Object[]} amb les dades de la plaça (si existeix cap plaça amb el numero {@code numberSpot}). Si
     * no existeix cap plaça amb el numero indicat, retorna {@code null}
     */
    Object[] getSpaceDataById(int numberSpot);

    /**
     * Comprova si existeix cap plaça amb un numero de plaça concret
     * @param numberSpot numero de plaça a comprovar
     * @return {@code true} si existeix una plaça amb el numero de plaça {@code numberSpot}, sino retorna {@code false}
     */
    boolean existsSpot(int numberSpot);

    /**
     * Actualitza les dades d'una plaça d'aparcament
     * @param numberSpot numero de plaça de la plaça a modificar
     * @param floor nova planta que es vol assignar a la plaça
     * @param type nou tipus de vehicle que es vol assignar a la plaça
     * @return {@code true} si la operació s'ha realitzat correctament, {@code false} altrament
     */
    boolean updateSpaceInfo(int numberSpot, int floor, String type);

    /**
     * Neteja les places de bots al arrancar. Si l'app s'havia tancat de cop amb el simulador actiu, les places queden
     * "ocupades". Amb aquet metode les posem a lliures aora al iniciar
     */
    void clearBotSpaces();
}
