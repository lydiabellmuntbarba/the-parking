package business;

import business.entities.Reservation;
import persistence.interfaces.IReservationDAO;
import persistence.interfaces.ISpaceDAO;
import persistence.interfaces.IVehicleDAO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestiona les reserves de places d'aparcament dels usuaris.
 * Permet crear, consultar i cancelar reserves, comprobant que les condicions siguin correctes.
 */
public class ReservationManager {

	private List<Reservation> reservations;
	private IReservationDAO reservationDAO;
	private ISpaceDAO spaceDAO;
	private IVehicleDAO vehicleDAO;

	/**
	 * Crea un {@code ReservationManager} buit sense DAOs.
	 */
	public ReservationManager() {
		this.reservations = new ArrayList<>();
	}

	/**
	 * Crea el manager de reserves amb els DAOs necessaris.
	 * @param reservationDAO DAO per les operacions sobre reserves
	 * @param spaceDAO DAO per consultar i actualitzar places
	 * @param vehicleDAO DAO per gestionar vehicles
	 */
	public ReservationManager(IReservationDAO reservationDAO, ISpaceDAO spaceDAO, IVehicleDAO vehicleDAO) {
		this();
		this.reservationDAO = reservationDAO;
		this.spaceDAO = spaceDAO;
		this.vehicleDAO = vehicleDAO;
	}

	/**
	 * Crea una nova reserva per un usuari en una plaça concreta. Comproba que la plaça estigui disponible,
	 * que l'usuari no tingui ja una reserva activa i registra el vehicle si no existia.
	 * @param userId id de l'usuari que fa la reserva
	 * @param spaceId numero de la plaça a reservar
	 * @param licensePlate matricula del vehicle assignat a la reserva
	 * @param vehicleType tipus de vehicle (CAR, MOTORCYCLE o LARGE_VEHICLE)
	 * @return true si la reserva s'ha creat correctament
	 */
	public boolean createReservation(int userId, int spaceId, String licensePlate, String vehicleType) {
		if (reservationDAO == null || spaceDAO == null || vehicleDAO == null || licensePlate == null) {
			return false;
		}

		// comprovem que la placa existeix i esta disponible
		Object[] spaceData = spaceDAO.getSpaceDataById(spaceId);
		if (spaceData == null) return false;

		boolean available = (boolean) spaceData[3];
		boolean reserved  = (boolean) spaceData[4];
		if (!available || reserved) return false;

		String normalizedPlate = licensePlate.trim().toUpperCase();
		if (normalizedPlate.isEmpty()) return false;

		// un usuari nomes pot tenir una reserva activa a la vegada
		if (reservationDAO.hasReservationForUser(userId)) return false;

		try {
			int idVehicle = vehicleDAO.getOrCreateVehicle(normalizedPlate, userId, vehicleType);
			if (idVehicle == -1) return false;

			if (!reservationDAO.addReservation(idVehicle, userId, spaceId)) return false;
			if (!spaceDAO.updateReserved(spaceId, true)) {
				reservationDAO.deleteReservation(userId, spaceId);
				return false;
			}

			// guardem la matricula a la placa perque es vegi al dashboard
			spaceDAO.updatePlate(spaceId, normalizedPlate);

			return true;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * Retorna les reserves de l'usuari per mostrar-les al dashboard.
	 * Cada String[] te: [plaça, pis, tipus, matricula, data].
	 * @param userId id de l'usuari
	 * @return llista de reserves, buida si no en te cap
	 */
	public List<String[]> getReservationsDataByUser(int userId) {
		if (reservationDAO == null) {
			return new ArrayList<>();
		}
		return reservationDAO.getReservationsDataByUser(userId);
	}

	/**
	 * Cancela la reserva d'un usuari per una plaça concreta i allibera la plaça.
	 * @param userId id de l'usuari que cancela la reserva
	 * @param spaceId numero de la plaça a alliberar
	 * @return true si s'ha cancelat correctament
	 */
	public boolean cancelReservationBySpace(int userId, int spaceId) {
		if (reservationDAO == null || spaceDAO == null) return false;

		boolean deleted = reservationDAO.deleteReservation(userId, spaceId);
		if (deleted) {
			spaceDAO.updateReserved(spaceId, false);
			spaceDAO.updatePlate(spaceId, null);  // netegem la matricula de la reserva
		}
		return deleted;
	}

	/**
	 * Retorna les entitats Reservation de l'usuari.
	 * @param userId id de l'usuari
	 * @return llista d'objectes Reservation
	 */
	public List<Reservation> getReservationsByUser(int userId) {
		if (reservationDAO == null) return new ArrayList<>();
		return reservationDAO.getReservationsByUserId(userId);
	}
}
