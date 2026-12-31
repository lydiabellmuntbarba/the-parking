package presentation.user;

import java.util.List;

/**
 * Interficie que defineix les operacions que ha de tenir qualsevol controller de reserves d'usuari.
 */
public interface IReservationController {

    /**
     * Retorna les places disponibles per un tipus de vehicle concret.
     * @param vehicleType tipus de vehicle (CAR, MOTORCYCLE o LARGE_VEHICLE)
     * @return llista de places disponibles, cada String[] amb [plaça, pis, tipus, estat]
     */
    List<String[]> getAvailableSpaces(String vehicleType);

    /**
     * Formalitza una reserva per a l'usuari actiu.
     * @param licensePlate matricula del vehicle a reservar
     * @param vehicleType tipus de vehicle
     * @param spaceCode numero de la plaça seleccionada
     * @return true si la reserva s'ha creat correctament
     */
    boolean makeReservation(String licensePlate, String vehicleType, String spaceCode);

    /**
     * Retorna les reserves actives de l'usuari indicat.
     * @param username nom de l'usuari
     * @return llista de reserves
     */
    List<String[]> getUserReservations(String username);

    /**
     * Cancela una reserva confirmant amb la matricula del vehicle.
     * @param spaceCode numero de la plaça a cancelar
     * @param licensePlate matricula que ha de coincidir amb la de la reserva
     * @return true si s'ha cancelat correctament
     */
    boolean cancelReservation(String spaceCode, String licensePlate);

    /**
     * Retorna el nom de l'usuari de la sessio activa.
     * @return nom d'usuari, o "User" si no hi ha sessio
     */
    String getCurrentUsername();
}
