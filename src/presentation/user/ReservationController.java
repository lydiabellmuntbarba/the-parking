package presentation.user;

import business.*;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller per la gestio de reserves del dashboard d'usuari. Permet fer reserves, cancelar-les
 * i refrescar la llista de reserves de l'usuari actiu.
 */
public class ReservationController implements IReservationController {

	private ReservationManager reservationManager;
	private SpaceManager spaceManager;
	private SessionManager sessionManager;
	private MainView mainView;

	/**
	 * Crea el controller de reserves i registra els listeners dels botons de la vista.
	 * @param rm manager per crear i cancelar reserves
	 * @param sm manager de places per obtenir les disponibles
	 * @param sess manager de sessio per obtenir l'usuari actiu
	 * @param mv vista principal de l'usuari on es mostren les reserves
	 */
	public ReservationController(ReservationManager rm, SpaceManager sm, SessionManager sess, MainView mv) {
		this.reservationManager = rm;
		this.spaceManager       = sm;
		this.sessionManager     = sess;
		this.mainView           = mv;

		initViewListeners();
	}

	private void initViewListeners() {
		mainView.getBotoReservation().addActionListener(e -> handleReservation());
		mainView.getBotoCancelReserva().addActionListener(e -> handleCancelReservation());
	}

	/**
	 * Retorna les places disponibles per al tipus de vehicle indicat.
	 * @param vehicleType tipus de vehicle a filtrar (CAR, MOTORCYCLE o LARGE_VEHICLE)
	 * @return llista de places disponibles, cada {@code String[]} amb [placa, pis, tipus, estat]
	 */
	@Override
	public List<String[]> getAvailableSpaces(String vehicleType) {
		List<Object[]> allSpaces = spaceManager.getAllSpaces();
		List<String[]> filtered  = new ArrayList<>();

		String typeToSearch = mapDisplayTypeToDb(vehicleType);

		for (Object[] s : allSpaces) {
			try {
				String  dbType      = String.valueOf(s[2]).toUpperCase().trim();
				boolean isAvailable = convertToBoolean(s[3]);
				boolean isReserved  = convertToBoolean(s[4]);

				if (dbType.equals(typeToSearch) && isAvailable && !isReserved) {
					filtered.add(new String[]{
							String.valueOf(s[0]),
							"Floor " + s[1],
							dbType,
							"Available"
					});
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return filtered;
	}

	private String mapDisplayTypeToDb(String displayType) {
		if (displayType == null) return "";
		String upper = displayType.toUpperCase().trim();
		if (upper.contains("LARGE"))      return "LARGE_VEHICLE";
		if (upper.contains("MOTORCYCLE")) return "MOTORCYCLE";
		if (upper.equals("CAR"))          return "CAR";
		return upper;
	}

	private boolean convertToBoolean(Object value) {
		if (value instanceof Boolean) return (Boolean) value;
		if (value instanceof Number)  return ((Number) value).intValue() == 1;
		return "true".equalsIgnoreCase(String.valueOf(value)) || "1".equals(String.valueOf(value));
	}

	/**
	 * Formalitza una reserva per a l'usuari actiu.
	 * @param licensePlate matricula del vehicle
	 * @param vehicleType tipus de vehicle
	 * @param spaceCode numero de la placa seleccionada
	 * @return true si la reserva s'ha creat correctament
	 */
	@Override
	public boolean makeReservation(String licensePlate, String vehicleType, String spaceCode) {
		int idUser = sessionManager.getCurrentUserId();
		if (idUser == -1) return false;

		try {
			int spaceId = Integer.parseInt(spaceCode);
			String dbVehicleType = mapDisplayTypeToDb(vehicleType);

			boolean ok = reservationManager.createReservation(idUser, spaceId, licensePlate, dbVehicleType);

			if (ok) {
				refreshReserves();
			}
			return ok;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * Retorna les reserves actives de l'usuari de la sessio activa.
	 * @param username nom de l'usuari (no s'utilitza directament, s'agafa de la sessio)
	 * @return llista de reserves de l'usuari actiu
	 */
	@Override
	public List<String[]> getUserReservations(String username) {
		int idUser = sessionManager.getCurrentUserId();
		if (idUser == -1) return new ArrayList<>();
		return reservationManager.getReservationsDataByUser(idUser);
	}

	/**
	 * Recarrega la llista de reserves de l'usuari i actualitza la vista.
	 */
	public void refreshReserves() {
		List<String[]> reserves = getUserReservations(getCurrentUsername());
		mainView.carregarReserves(reserves);
	}

	private void handleCancelReservation() {
		String spaceCode = mainView.getSelectedReservationSpaceCode();
		String plate     = mainView.getSelectedReservationPlate();

		if (spaceCode == null) return;

		String input = JOptionPane.showInputDialog(
				mainView,
				"To confirm cancellation of space " + spaceCode
						+ ", enter the license plate (" + plate + "):",
				"Confirm Cancellation",
				JOptionPane.WARNING_MESSAGE);

		if (input == null) return;

		if (!input.trim().equalsIgnoreCase(plate)) {
			JOptionPane.showMessageDialog(mainView,
					"License plate does not match. Cancellation rejected.",
					"Error", JOptionPane.ERROR_MESSAGE);
			return;
		}

		boolean ok = cancelReservation(spaceCode, plate);
		if (ok) {
			JOptionPane.showMessageDialog(mainView,
					"Reservation for space " + spaceCode + " cancelled successfully.",
					"Done", JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(mainView,
					"Could not cancel the reservation.",
					"Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	/**
	 * Cancela la reserva de la placa indicada verificant la matricula del vehicle.
	 * @param spaceCode numero de la placa a cancelar
	 * @param licensePlate matricula associada a la reserva
	 * @return true si s'ha cancelat correctament
	 */
	@Override
	public boolean cancelReservation(String spaceCode, String licensePlate) {
		int idUser = sessionManager.getCurrentUserId();
		if (idUser == -1) return false;

		try {
			int spaceId = Integer.parseInt(spaceCode);
			boolean ok  = reservationManager.cancelReservationBySpace(idUser, spaceId);

			if (ok) {
				mainView.carregarPlaces(spaceManager.getAllSpaces(), sessionManager.getCurrentUserId());
				refreshReserves();
			}
			return ok;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * @return nom de l'usuari de la sessio activa, o "User" si no hi ha sessio
	 */
	@Override
	public String getCurrentUsername() {
		String nom = sessionManager.getCurrentUsername();
		if (nom == null) {
			return "User";
		}
		return nom;
	}

	/**
	 * Obre el wizard de reserva. Si l'usuari ja te una reserva activa mostra un avis i no obre el dialeg.
	 */
	public void handleReservation() {
		// si ja te una reserva no pot fer-ne una altra
		// ho comprovem aqui per no obrir el dialeg innecesariament
		int idUser = sessionManager.getCurrentUserId();
		if (!reservationManager.getReservationsDataByUser(idUser).isEmpty()) {
			JOptionPane.showMessageDialog(mainView,
					"Ja tens una reserva activa. Cancel·la primer per poder fer-ne una de nova.",
					"Reserva activa",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		ReservationView view = new ReservationView();
		view.setController(this);

		JDialog dialog = new JDialog(mainView, "Make a Reservation", true);
		dialog.add(view);
		dialog.pack();
		dialog.setSize(850, 600);
		dialog.setLocationRelativeTo(mainView);

		view.addPropertyChangeListener("navigate", evt -> {
			if ("CANCEL_RESERVATION_VIEW".equals(evt.getNewValue())) {
				dialog.dispose();
				mainView.scrollToReserves();
			}
		});

		dialog.setVisible(true);
	}

}
