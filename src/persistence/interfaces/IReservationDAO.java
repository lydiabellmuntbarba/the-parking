package persistence.interfaces;

import business.entities.Reservation;
import java.sql.SQLException;
import java.util.List;

/**
 * Interficie DAO per les operacions sobre reserves a la base de dades.
 */
public interface IReservationDAO {
    /**
     * Insereix una nova reserva a la base de dades.
     * @param idVehicle id del vehicle reservat
     * @param idUser id de l'usuari que fa la reserva
     * @param numberSpot numero de la plaça reservada
     * @return true si s'ha inserit correctament
     * @throws SQLException si hi ha error a la bbdd
     */
    boolean addReservation(int idVehicle, int idUser, int numberSpot) throws SQLException;

    /**
     * Elimina totes les reserves d'un usuari. S'usa al cancelar o eliminar compte.
     * @param idUser id de l'usuari
     * @return true si s'ha eliminat correctament
     */
    boolean deleteReservationByUser(int idUser);

    /**
     * Retorna el numero de la plaça reservada per un usuari.
     * @param idUser id de l'usuari
     * @return numero de la plaça, o -1 si no te cap reserva
     */
    int getReservedSpotByUser(int idUser);

    /**
     * Comproba si un usuari te alguna reserva activa.
     * @param idUser id de l'usuari
     * @return true si te reserva
     */
    boolean hasReservationForUser(int idUser);

    /**
     * Comproba si una plaça te alguna reserva activa.
     * @param numberSpot numero de la plaça
     * @return true si te reserva
     */
    boolean hasReservationForSpot(int numberSpot);

    /**
     * Retorna el numero de la plaça reservada per un vehicle concret.
     * @param idVehicle id del vehicle
     * @return numero de la plaça, o -1 si no te reserva
     */
    int getReservedSpotByVehicle(int idVehicle);

    /**
     * Retorna l'id del vehicle que te reservada una plaça.
     * @param numberSpot numero de la plaça
     * @return id del vehicle, o -1 si no te reserva
     */
    int getVehicleIdByReservedSpot(int numberSpot);

    /**
     * Retorna l'id de l'usuari que te reservada una plaça.
     * @param numberSpot numero de la plaça
     * @return id de l'usuari, o -1 si no te reserva
     */
    int getUserByReservedSpot(int numberSpot);

    /**
     * Elimina la reserva d'un usuari per una plaça concreta.
     * @param userId id de l'usuari
     * @param spaceId numero de la plaça
     * @return true si s'ha eliminat correctament
     */
    boolean deleteReservation(int userId, int spaceId);

    /**
     * Retorna les reserves d'un usuari com a llista d'entitats Reservation.
     * @param userId id de l'usuari
     * @return llista de reserves
     */
    List<Reservation> getReservationsByUserId(int userId);

    /**
     * Retorna les reserves d'un usuari amb totes les dades per mostrar al dashboard.
     * Cada String[] te: [plaça, pis, tipus, matricula, data].
     * @param userId id de l'usuari
     * @return llista de dades de reserves
     */
    List<String[]> getReservationsDataByUser(int userId);
}
