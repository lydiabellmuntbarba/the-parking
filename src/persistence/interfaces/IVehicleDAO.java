package persistence.interfaces;

/**
 * Interficie DAO per les operacions sobre vehicles a la base de dades.
 */
public interface IVehicleDAO {
    /**
     * Insereix un nou vehicle a la base de dades.
     * @param type tipus de vehicle (CAR, MOTORCYCLE o LARGE_VEHICLE)
     * @param plate matricula del vehicle
     * @param idUser id de l'usuari propietari
     * @return true si s'ha inserit correctament
     */
    boolean addVehicle(String type, String plate, int idUser);

    /**
     * Comproba si ja existeix un vehicle amb la matricula indicada.
     * @param plate matricula a buscar
     * @return true si existeix
     */
    boolean existsVehicleByPlate(String plate);

    /**
     * Retorna la matricula del primer vehicle d'un usuari.
     * @param idUser id de l'usuari
     * @return matricula, o null si no en te cap
     */
    String getPlateByUserId(int idUser);

    /**
     * Retorna l'id d'un vehicle a partir de la seva matricula.
     * @param plate matricula del vehicle
     * @return id del vehicle, o -1 si no existeix
     */
    int getVehicleIdByPlate(String plate);

    /**
     * Retorna l'id de l'usuari propietari del vehicle amb la matricula indicada.
     * @param plate matricula del vehicle
     * @return id de l'usuari propietari, o -1 si no existeix
     */
    int getUserIdByPlate(String plate);

    /**
     * Elimina tots els vehicles d'un usuari. S'usa quan s'elimina el compte.
     * @param idUser id de l'usuari
     * @return true si s'ha eliminat correctament
     */
    boolean deleteVehiclesByUser(int idUser);

    /**
     * Busca un vehicle per matricula i si no existeix el crea. Retorna sempre l'id del vehicle.
     * @param plate matricula del vehicle
     * @param userId id de l'usuari propietari
     * @param type tipus de vehicle
     * @return id del vehicle existent o del que s'acaba de crear, o -1 si hi ha error
     */
    int getOrCreateVehicle(String plate, int userId, String type);
}
