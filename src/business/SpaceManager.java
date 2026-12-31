package business;

import persistence.interfaces.IActivityDAO;
import persistence.interfaces.INotificationDAO;
import persistence.interfaces.IReservationDAO;
import persistence.interfaces.ISpaceDAO;
import persistence.interfaces.IUserDAO;
import persistence.interfaces.IVehicleDAO;

import java.util.List;


/**
 * Gestiona totes les operacions sobre les places d'aparcament: crear, editar, eliminar, reservar i alliberar.
 * Tambe s'encarrega de notificar als usuaris quan l'admin fa canvis a les seves reserves.
 */
public class SpaceManager {

    private final ISpaceDAO spaceDAO;
    private final IReservationDAO reservationDAO;
    private final INotificationDAO notificationDAO;
    private final IUserDAO userDAO;
    private final IVehicleDAO vehicleDAO;
    private IActivityDAO activityDAO;


    /**
     * Constructor de {@code SpaceManager} amb DAOs per les plaçes d'aparcament, les reserves, les notificacions, usuaris i vehicles.
     * @param spaceDAO DAO per les places d'aparcament
     * @param reservationDAO DAO per les reserves
     * @param notificationDAO DAO per les notificacions
     * @param userDAO DAO pels usuaris
     * @param vehicleDAO DAO pels vehicles
     */
    public SpaceManager(ISpaceDAO spaceDAO, IReservationDAO reservationDAO, INotificationDAO notificationDAO,
                        IUserDAO userDAO, IVehicleDAO vehicleDAO) {
        this.spaceDAO = spaceDAO;
        this.reservationDAO = reservationDAO;
        this.notificationDAO = notificationDAO;
        this.userDAO = userDAO;
        this.vehicleDAO = vehicleDAO;
    }

    /**
     * Crea el manager de places amb tots els DAOs necessaris incloent el d'activitat.
     * @param spaceDAO DAO per les places
     * @param reservationDAO DAO per les reserves
     * @param notificationDAO DAO per les notificacions
     * @param userDAO DAO per consultar usuaris
     * @param vehicleDAO DAO per els vehicles
     * @param activityDAO DAO per registrar l'activitat
     */
    public SpaceManager(ISpaceDAO spaceDAO, IReservationDAO reservationDAO, INotificationDAO notificationDAO,
                        IUserDAO userDAO, IVehicleDAO vehicleDAO, IActivityDAO activityDAO) {
        this(spaceDAO, reservationDAO, notificationDAO, userDAO, vehicleDAO);
        this.activityDAO = activityDAO;
    }

    /**
     * Busca la plaça de parking per quina matrícula està ocupant-la.
     * @param plate Matrícula que es vol cercar
     * @return {@code int} amb el numero de plaça on es troba la matrícula {@code plate}. Si no es troba la matrícula a
     * cap plaça, retorna {@code -1}
     */
    public int getSpaceByLicensePlate(String plate) {
        if (plate == null) {
            return -1;
        }
        return spaceDAO.findByLicensePlate(plate.trim().toUpperCase());
    }

    /**
     * Retorna el nombre total de places del parking.
     * @return total de places existents
     */
    public int getTotalSpacesCount() {
        return spaceDAO.countTotalSpaces();
    }

    /**
     * Retorna el nombre de places que en aquest moment estan ocupades per vehicles.
     * @return nombre de places ocupades
     */
    public int getOccupiedSpacesCount() {
        return (int) getAllSpaces().stream().filter(space -> !(boolean) space[3]).count();
    }

    /**
     * Retorna el nombre de places lliures (total menys ocupades).
     * @return nombre de places disponibles
     */
    public int getAvailableSpacesCount() {
        return getTotalSpacesCount() - getOccupiedSpacesCount();
    }


    /**
     * Crea una nova plaça de parking. Retorna null si tot ok, o missatge d'error
     * @param numberSpot Nombre de la nova plaça d'aparcament
     * @param floor Pis on es crearà la nova plaça
     * @param tipusVehicle Tipus de vehicle associat a la nova plaça
     * @return {@code null} en cas que no hi hagi hagut errors, en cas contrari, retorna una {@code String} amb el
     * missatge d'error corresponent
     */
    public String createSpace(int numberSpot, int floor, String tipusVehicle) {

        if (spaceDAO.existsSpot(numberSpot)) {
            return "Ja existeix una plaça amb el numero " + numberSpot;
        }

        if (floor < 0) {
            return "El numero de pis no pot ser negatiu";
        }

        if (!isValidType(tipusVehicle)) {
            return "Tipus de vehicle no valid. Ha de ser MOTORCYCLE, CAR o LARGE_VEHICLE";
        }

        // les places noves es creen buides (available=true) i sense reserva (reserved=false)
        try {
            boolean ok = spaceDAO.addParkingSlot(numberSpot, floor, tipusVehicle, false, true, null);
            if (ok) {
                return null; // null vol dir que ha anat be
            } else {
                return "Error al crear la plaça a la base de dades";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Error de connexio al crear la placa";
        }
    }


    /**
     * Edita una placa existent (canvia pis i tipus). Retorna null si ok, o error
     * @param numberSpot Numero de la plaça de parking a editar
     * @param nouPis Nou pis que s'assignarà a la plaça de parking
     * @param nouTipus Nou tipus de vehicle que s'assignarà a la plaça de parking
     * @return {@code null} si no hi ha hagut errors. Altrament, retorna el missatge d'error adient en una {@code String}
     */
    public String editSpace(int numberSpot, int nouPis, String nouTipus) {
        if (!spaceDAO.existsSpot(numberSpot)) {
            return "No existeix cap placa amb el numero " + numberSpot;
        }

        if (nouPis < 0) {
            return "El numero de pis no pot ser negatiu";
        }

        if (!isValidType(nouTipus)) {
            return "Tipus de vehicle no valid. Ha de ser MOTORCYCLE, CAR o LARGE_VEHICLE";
        }

        boolean ok = spaceDAO.updateSpaceInfo(numberSpot, nouPis, nouTipus);
        if (ok) {
            return null;
        } else {
            return "Error al editar la placa";
        }
    }


    /**
     * Elimina una placa del parking. Comprova que estigui buida (lliure)
     * Si esta reservada pero buida, reassigna o cancela la reserva
     * @param numberSpot Numero de la plaça a eliminar
     * @return {@code null} si ok, o missatge d'error
     */
    public String deleteSpace(int numberSpot) {
        Object[] dadesPlaca = spaceDAO.getSpaceDataById(numberSpot);

        if (dadesPlaca == null) {
            return "No existeix cap placa amb el numero " + numberSpot;
        }

        boolean esLliure = (boolean) dadesPlaca[3];
        boolean estaReservada = (boolean) dadesPlaca[4];
        String tipusVehicle = (String) dadesPlaca[2];

        // la placa ha d'estar buida (sense vehicle aparcat)
        if (!esLliure) {
            return "No es pot eliminar una placa que esta ocupada. Primer ha de sortir el vehicle";
        }

        // si esta reservada, cal gestionar la reserva primer
        if (estaReservada) {
            int idUser = reservationDAO.getUserByReservedSpot(numberSpot);
            int idVehicle = reservationDAO.getVehicleIdByReservedSpot(numberSpot);
            if (idUser != -1) {
                boolean ok = cancelReservationByAdmin(idUser, numberSpot, tipusVehicle, idVehicle);
                if (!ok) {
                    return "Error al gestionar la reserva d'aquesta placa";
                }
            }
        }

        boolean deleted = spaceDAO.deleteParkingSlot(numberSpot);
        if (deleted) {
            return null;
        } else {
            return "Error al eliminar la placa de la base de dades";
        }
    }


    /**
     * Retorna totes les places del parking com a llista de dades brutes
     * Cada element: [numberSpot, floor, type, available, reserved, plate]
     * @return Totes les dades de les plaçaes de parking emmagatzemades a la base de dades
     */
    public List<Object[]> getAllSpaces() {
        return spaceDAO.getAllSpacesData();
    }


    /**
     * Retorna les dades d'una placa concreta
     * Format: [numberSpot, floor, type, available, reserved, plate]
     * @param numberSpot Numero de la plaça de parking a consultar
     * @return Array amb les dades de la plaça de parking seleccionada
     */
    public Object[] getSpaceDetails(int numberSpot) {
        return spaceDAO.getSpaceDataById(numberSpot);
    }

    /**
     * Reserva una plaça per un usuari amb una matricula concreta. Comproba que la plaça estigui disponible
     * i que l'usuari no tingui ja una reserva activa.
     * @param idUser id de l'usuari que fa la reserva
     * @param numberSpot numero de la plaça a reservar
     * @param plate matricula del vehicle que fara la reserva
     * @return null si tot ha anat be, o un missatge d'error si no s'ha pogut fer
     */
    public String reserveSpace(int idUser, int numberSpot, String plate) {
        Object[] spotData = spaceDAO.getSpaceDataById(numberSpot);
        if (spotData == null) {
            return "No existeix cap placa amb el numero " + numberSpot;
        }

        boolean available = (boolean) spotData[3];
        boolean reserved = (boolean) spotData[4];
        String spotType = (String) spotData[2];

        if (!available) {
            return "No es pot reservar una placa ocupada";
        }

        if (reserved || reservationDAO.hasReservationForSpot(numberSpot)) {
            return "La placa " + numberSpot + " ja esta reservada";
        }

        if (reservationDAO.hasReservationForUser(idUser)) {
            return "Aquest usuari ja te una reserva activa";
        }

        if (plate == null || plate.trim().isEmpty()) {
            return "Cal indicar una matricula per fer la reserva";
        }

        String normalizedPlate = plate.trim().toUpperCase();

        try {
            if (!vehicleDAO.existsVehicleByPlate(normalizedPlate)) {
                boolean created = vehicleDAO.addVehicle(spotType, normalizedPlate, idUser);
                if (!created) {
                    return "No s'ha pogut registrar el vehicle de la reserva";
                }
            }

            int idVehicle = vehicleDAO.getVehicleIdByPlate(normalizedPlate);
            if (idVehicle == -1) {
                return "No s'ha pogut identificar el vehicle de la reserva";
            }

            boolean reservedOk = reservationDAO.addReservation(idVehicle, idUser, numberSpot);
            if (!reservedOk) {
                return "No s'ha pogut guardar la reserva";
            }

            if (!spaceDAO.updateReserved(numberSpot, true)) {
                reservationDAO.deleteReservationByUser(idUser);
                return "No s'ha pogut actualitzar l'estat de la placa reservada";
            }

            // guardem la matricula a la placa per que es pugui veure al dashboard
            spaceDAO.updatePlate(numberSpot, normalizedPlate);
        } catch (Exception e) {
            e.printStackTrace();
            return "Error de connexió al crear la reserva";
        }

        return null;
    }


    /**
     * Retorna el nom de l'usuari que te reservada una placa
     * Retorna null si no esta reservada o si no trobem l'usuari
     * @param numberSpot Numero de la plaça reservada a consultar
     * @return {@code String} amb el nom d'usuari associat a la plaça de parking reservada. En cas que la plaça no
     * estigui reservada, retorna {@code -1}
     */
    public String getReservingUserName(int numberSpot) {
        int idUser = reservationDAO.getUserByReservedSpot(numberSpot);
        if (idUser == -1) {
            return null;
        }
        return userDAO.getUserNameById(idUser);
    }


    /**
     * Cancela la reserva d'una placa concreta (sense eliminar la placa)
     * @param numberSpot Numero de la plaça de la que es vol cancelar la reserva
     * @return {@code null} si ok, o missatge d'error
     */
    public String cancelReservationForSpot(int numberSpot) {
        Object[] dadesPlaca = spaceDAO.getSpaceDataById(numberSpot);
        if (dadesPlaca == null) {
            return "No existeix cap placa amb el numero " + numberSpot;
        }

        boolean estaReservada = (boolean) dadesPlaca[4];
        if (!estaReservada) {
            return "La plaça " + numberSpot + " no te cap reserva activa";
        }

        int idUser = reservationDAO.getUserByReservedSpot(numberSpot);
        int idVehicle = reservationDAO.getVehicleIdByReservedSpot(numberSpot);

        if (idUser == -1) {
            // revisar: la placa esta marcada com reservada pero no hi ha reserva a la taula
            return "No s'ha trobat l'usuari de la reserva";
        }

        String tipusVehicle = (String) dadesPlaca[2];
        boolean ok = cancelReservationByAdmin(idUser, numberSpot, tipusVehicle, idVehicle);
        if (ok) {
            return null;
        } else {
            return "Error al cancelar la reserva";
        }
    }

    /**
     * Cancela una reserva per part de l'admin i notifica l'usuari
     * @param idUser ID de l'usuari del que es cancela una reserva
     * @param numberSpot Numero de la plaça reservada que es vol cancelar
     * @param spotType Tipus de vehicle associat a la plaça reservada a cancelar
     * @param idVehicle ID del vehicle associat a la plaça reservada a cancelar
     * @return {@code true} Si s'ha cancelat al reserva amb èxit, {@code false} en cas contrari
     */
    public boolean cancelReservationByAdmin(int idUser, int numberSpot, String spotType, int idVehicle) {

        // esborra la reserva actual
        boolean deleted = reservationDAO.deleteReservationByUser(idUser);
        if (!deleted) return false;

        // allibera la placa original i esborrar la matricula
        spaceDAO.updateReserved(numberSpot, false);
        spaceDAO.updatePlate(numberSpot, null);

        // busca una plaça amb el mateix tipus, disponible i no reservada
        int newSpot = findEquivalentSpot(spotType, numberSpot);

        String message;
        if (newSpot != -1) {
            // reassignar reserva a plaça nova
            try {
                if (idVehicle != -1 && reservationDAO.addReservation(idVehicle, idUser, newSpot)
                        && spaceDAO.updateReserved(newSpot, true)) {
                    message = "La teva reserva ha estat reassignada pel administrador a la placa " + newSpot;
                } else {
                    message = "La teva reserva ha estat cancel·lada per l'administrador. No hi havia cap placa equivalent disponible";
                }
            } catch (Exception e) {
                e.printStackTrace();
                message = "La teva reserva ha estat cancel·lada per l'administrador. No hi havia cap placa equivalent disponible";
            }
        } else {
            // no hi ha plaça es cancela la reserva
            message = "La teva reserva ha estat cancel·lada per l'administrador. No hi havia cap placa equivalent disponible";
        }

        // notifica al usuari (isRead=false -> la veuran al proper login)
        notificationDAO.insertNotification(message, "admin_cancel", false, idUser);

        return true;
    }


    // busca una placa equivalent del mateix tipus (per reassignar reserves)
    private int findEquivalentSpot(String spotType, int excludeSpot) {
        return spaceDAO.findAvailableUnreservedByType(spotType, excludeSpot);
    }

    /**
     * Fa que un vehicle ocupi una plaça disponible. Si la matricula te reserva utilitza aquella plaça,
     * sino busca una de lliure del tipus indicat.
     * @param plate matricula del vehicle
     * @param spotType tipus de plaça necessaria (CAR, MOTORCYCLE o LARGE_VEHICLE)
     * @return dades de la plaça assignada, o null si no n'hi ha cap disponible
     */
    public Object[] occupyAvailableSpace(String plate, String spotType) {
        if (plate == null || plate.trim().isEmpty()) {
            return null;
        }

        String normalizedPlate = plate.trim().toUpperCase();
        int currentSpot = spaceDAO.findByLicensePlate(normalizedPlate);
        if (currentSpot != -1) {
            return spaceDAO.getSpaceDataById(currentSpot);
        }

        int reservedSpot = -1;

        if (vehicleDAO.existsVehicleByPlate(normalizedPlate)) {
            int reservedVehicleId = vehicleDAO.getVehicleIdByPlate(normalizedPlate);
            if (reservedVehicleId != -1) {
                reservedSpot = reservationDAO.getReservedSpotByVehicle(reservedVehicleId);
            }
        }

        int numberSpot;
        if (reservedSpot != -1) {
            numberSpot = reservedSpot;
        } else {
            String tipusNormalitzat = null;
            if (spotType != null) {
                tipusNormalitzat = spotType.toUpperCase();
            }
            numberSpot = spaceDAO.getOneAvailableUnreservedSpot(tipusNormalitzat);
        }
        if (numberSpot == -1) {
            return null;
        }

        Object[] spaceData = spaceDAO.getSpaceDataById(numberSpot);
        if (spaceData == null || !(boolean) spaceData[3]) {
            return null;
        }

        if (!spaceDAO.updatePlate(numberSpot, normalizedPlate)) {
            return null;
        }
        if (!spaceDAO.updateAvailability(numberSpot, false)) {
            spaceDAO.updatePlate(numberSpot, null);
            return null;
        }

        return spaceDAO.getSpaceDataById(numberSpot);
    }

    /**
     * Allibera la plaça ocupada pel vehicle amb la matricula indicada (sortida del parking).
     * Registra la sortida a l'historial d'activitat.
     * @param plate matricula del vehicle que surt
     * @param currentUserId id de l'usuari actiu per verificar que el vehicle li pertany
     * @return null si s'ha alliberat correctament, o un missatge d'error si no s'ha pogut fer
     */
    public String releaseOccupiedSpace(String plate, int currentUserId) {
        if (plate == null || plate.trim().isEmpty()) {
            return "Cal indicar la matricula del vehicle.";
        }

        if (currentUserId == -1) {
            return "No hi ha cap sessio activa.";
        }

        String normalizedPlate = plate.trim().toUpperCase();
        int numberSpot = spaceDAO.findByLicensePlate(normalizedPlate);
        if (numberSpot == -1) {
            return "No s'ha trobat cap vehicle amb aquesta matricula.";
        }

        int ownerId = vehicleDAO.getUserIdByPlate(normalizedPlate);
        if (ownerId == -1) {
            return "No s'ha pogut identificar el propietari del vehicle.";
        }

        if (ownerId != currentUserId) {
            return "Només pots treure el teu propi vehicle.";
        }

        // agafem l'idVehicle abans de borrar-lo, sino despres no el podem trobar
        int idVehicle = vehicleDAO.getVehicleIdByPlate(normalizedPlate);

        // important: hem d'esborrar tambe idVehicle sino el COALESCE del SQL segueix
        // retornant la matricula antiga via el JOIN amb la taula vehicle
        spaceDAO.updateVehicle(numberSpot, null);
        boolean plateCleared = spaceDAO.updatePlate(numberSpot, null);
        boolean availableUpdated = spaceDAO.updateAvailability(numberSpot, true);

        // registrem la sortida a l'historial d'activitat
        if (plateCleared && availableUpdated && activityDAO != null && idVehicle != -1) {
            activityDAO.insertActivity("EXIT", idVehicle, numberSpot);
        }

        return (plateCleared && availableUpdated) ? null : "No s'ha pogut alliberar la plaça.";
    }


    /**
     * Elimina una plaça del parking. Si esta reservada, primer cancela la reserva i notifica l'usuari.
     * @param numberSpot numero de la plaça a eliminar
     * @param isReserved indica si la plaça te una reserva activa
     * @param spotType tipus de vehicle de la plaça
     * @param idUser id de l'usuari que te la reserva (si en te)
     * @param idVehicle id del vehicle reservat (si n'hi ha)
     * @return true si s'ha eliminat correctament
     */
    public boolean deleteParkingSlot(int numberSpot, boolean isReserved, String spotType, int idUser, int idVehicle) {
        if (isReserved) {
            boolean ok = cancelReservationByAdmin(idUser, numberSpot, spotType, idVehicle);
            if (!ok) return false;
        }
        return spaceDAO.deleteParkingSlot(numberSpot);
    }

    /**
     * Neteja les places ocupades per bots al iniciar l'app.
     * Aixo passa si l'app s'havia tancat amb el simulador actiu i les places van quedar com a ocupades.
     */
    public void alliberarBotsAlIniciar() {
        spaceDAO.clearBotSpaces();
    }

    // comprova si el tipus de vehicle es valid
    private boolean isValidType(String tipus) {
        return "MOTORCYCLE".equals(tipus) || "CAR".equals(tipus) || "LARGE_VEHICLE".equals(tipus);
    }

}
