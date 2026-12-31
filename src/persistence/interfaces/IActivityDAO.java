package persistence.interfaces;

/**
 * Interficie DAO per registrar el historial d'entrades i sortides de vehicles.
 */
public interface IActivityDAO {
    /**
     * Insereix un registre d'activitat (entrada o sortida) a la base de dades.
     * @param accessType tipus d'accés: "ENTRY" per entrada o "EXIT" per sortida
     * @param idVehicle id del vehicle que ha entrat o sortit
     * @param numberSpot numero de la plaça associada
     * @return true si s'ha inserit correctament
     */
    boolean insertActivity(String accessType, int idVehicle, int numberSpot);
}
