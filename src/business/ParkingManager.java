package business;

import business.entities.ParkingSpace;
import business.entities.VehicleType;
import persistence.interfaces.IActivityDAO;
import persistence.interfaces.IReservationDAO;
import persistence.interfaces.ISpaceDAO;
import persistence.interfaces.IVehicleDAO;

/**
 * Gestiona les entrades i sortides de vehicles al parking.
 * S'encarrega de buscar places disponibles, assignar-les i registrar l'activitat.
 */
public class ParkingManager {

    private IVehicleDAO vehicleDAO;
    private ISpaceDAO occupancyDAO;
    private IReservationDAO reservationDAO;
    private IActivityDAO activityDAO;

    /**
     * Crea un {@code ParkingManager} buit sense DAOs.
     */
    public ParkingManager() {
    }

    /**
     * Constructor. Crea un {@code ParkingManager} amb DAOs per gestionar vehicles i ocupació
     * @param vehicleDAO DAO de vehicles
     * @param occupancyDAO DAO d'ocupació
     */
    public ParkingManager(IVehicleDAO vehicleDAO, ISpaceDAO occupancyDAO) {
        this.vehicleDAO = vehicleDAO;
        this.occupancyDAO = occupancyDAO;
    }

    /**
     * Constructor. Crea un {@code ParkingManager} amb DAOs per gestionar vehicles, ocupació i reserves
     * @param vehicleDAO DAO de vehicles
     * @param occupancyDAO DAO de ocupació
     * @param reservationDAO DAO de reserves
     */
    public ParkingManager(IVehicleDAO vehicleDAO, ISpaceDAO occupancyDAO, IReservationDAO reservationDAO) {
        this(vehicleDAO, occupancyDAO);
        this.reservationDAO = reservationDAO;
    }

    /**
     * Crea el manager de parking amb tots els DAOs necessaris.
     * @param vehicleDAO DAO per gestionar vehicles
     * @param occupancyDAO DAO per gestionar les places
     * @param reservationDAO DAO per consultar les reserves
     * @param activityDAO DAO per registrar entrades i sortides
     */
    public ParkingManager(IVehicleDAO vehicleDAO, ISpaceDAO occupancyDAO, IReservationDAO reservationDAO, IActivityDAO activityDAO) {
        this(vehicleDAO, occupancyDAO, reservationDAO);
        this.activityDAO = activityDAO;
    }

    /**
     * Gestiona l'entrada d'un vehicle al parking.
     * Primer comproba si el vehicle ja esta aparcat, despres mira si te plaça reservada i si no en te busca una de lliure del tipus indicat.
     * Un cop assignada la plaça, registra l'entrada a l'historial d'activitat.
     * @param licensePlate matricula del vehicle que vol entrar (es normalitza a majuscules)
     * @param vehicleTypeStr tipus de vehicle en format String (CAR, MOTORCYCLE o LARGE_VEHICLE)
     * @param userId id de l'usuari que entra el vehicle, -1 si es un bot
     * @return EntryResult amb la plaça assignada si tot ha anat be, o un missatge d'error si no s'ha pogut fer l'entrada
     */
    public EntryResult processEntry(String licensePlate, String vehicleTypeStr, int userId) {
        if (occupancyDAO == null || vehicleDAO == null || licensePlate == null || vehicleTypeStr == null) {
            return EntryResult.error("No s'ha pogut processar l'entrada del vehicle.");
        }

        VehicleType vehicleType;
        try {
            vehicleType = VehicleType.valueOf(vehicleTypeStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            return EntryResult.error("Tipus de vehicle no valid.");
        }

        String normalizedPlate = licensePlate.trim().toUpperCase();
        if (normalizedPlate.isEmpty()) {
            return EntryResult.error("Cal indicar la matricula del vehicle.");
        }

        int currentSpot = occupancyDAO.findByLicensePlate(normalizedPlate);
        if (currentSpot != -1) {
            return EntryResult.error("This vehicle is already parked in space " + currentSpot + ".");
        }

        int idVehicle = vehicleDAO.getVehicleIdByPlate(normalizedPlate);
        int reservedSpot = -1;
        if (idVehicle != -1 && reservationDAO != null) {
            reservedSpot = reservationDAO.getReservedSpotByVehicle(idVehicle);
        }

        // si te plaça reservada usem aquella, sino busquem una de lliure del tipus indicat
        int numberSpot;
        if (reservedSpot != -1) {
            numberSpot = reservedSpot;
        } else {
            numberSpot = occupancyDAO.getOneAvailableUnreservedSpot(vehicleType.name());
        }
        if (numberSpot == -1) {
            return EntryResult.error("No hi ha places disponibles per aquest tipus de vehicle.");
        }

        if (idVehicle == -1) {
            idVehicle = ensureVehicleId(normalizedPlate, userId, vehicleType);
            if (idVehicle == -1) {
                return EntryResult.error("No s'ha pogut registrar el vehicle.");
            }
        }

        if (!linkSpotToVehicle(numberSpot, idVehicle, normalizedPlate)) {
            return EntryResult.error("No s'ha pogut assignar la plaça al vehicle.");
        }

        // registrem l'entrada a l'historial d'activitat
        if (activityDAO != null) {
            activityDAO.insertActivity("ENTRY", idVehicle, numberSpot);
        }

        return EntryResult.success(toParkingSpace(occupancyDAO.getSpaceDataById(numberSpot)));
    }

    private ParkingSpace toParkingSpace(Object[] row) {
        if (row == null || row.length < 6) {
            return null;
        }

        return new ParkingSpace(
                (int) row[0],
                (int) row[1],
                (String) row[2],
                (boolean) row[3],
                (boolean) row[4],
                (String) row[5]
        );
    }

    private boolean linkSpotToVehicle(int numberSpot, int idVehicle, String plate) {
        if (!occupancyDAO.updateVehicle(numberSpot, idVehicle)) {
            return false;
        }

        if (!occupancyDAO.updatePlate(numberSpot, plate)) {
            occupancyDAO.updateVehicle(numberSpot, null);
            return false;
        }

        if (!occupancyDAO.updateAvailability(numberSpot, false)) {
            occupancyDAO.updatePlate(numberSpot, null);
            occupancyDAO.updateVehicle(numberSpot, null);
            return false;
        }

        return true;
    }

    private int ensureVehicleId(String plate, int userId, VehicleType vehicleType) {
        int idVehicle = vehicleDAO.getVehicleIdByPlate(plate);
        if (idVehicle != -1) {
            return idVehicle;
        }

        if (userId < 0) {
            return -1;
        }

        return vehicleDAO.getOrCreateVehicle(plate, userId, vehicleType.name());
    }

    /**
     * Classe per tractar les dades sobre el resultat d'una operació d'entrada al parking
     */
    public static class EntryResult {
        private final ParkingSpace parkingSpace;
        private final String message;

        private EntryResult(ParkingSpace parkingSpace, String message) {
            this.parkingSpace = parkingSpace;
            this.message = message;
        }

        /**
         * Retorna una instància de {@code EntryResult} exitosa
         * @param parkingSpace instància de {@code ParkingSpace} associada a la entrada
         * @return Instància de {@code EntryResult} exitosa
         */
        public static EntryResult success(ParkingSpace parkingSpace) {
            return new EntryResult(parkingSpace, null);
        }

        /**
         * Retorna una instàncie de {@code EntryResult} que representa una entrada errònia
         * @param message Missatge d'error
         * @return instància errònia de {@code EntryResult}
         */
        public static EntryResult error(String message) {
            return new EntryResult(null, message);
        }

        /**
         * @return {@code true} Si aquesta {@code EntryResult} representa una operació exitosa, en cas contrari
         * retorna {@code false}
         */
        public boolean isSuccess() {
            return parkingSpace != null;
        }

        /**
         * @return l'ID de la plaça de pàrking associada al {@code EntryResult} si ha estat exitosa,
         * o {@code -1} en cas contrari.
         */
        public int getSpaceId() {
            if (parkingSpace == null) {
                return -1;
            }
            return parkingSpace.getId();
        }

        /**
         * @return {@code String} amb el missatge associat a la operació d'entrada corresponent a aquesta {@code EntryResult}
         */
        public String getMessage() {
            return message;
        }
    }

}
