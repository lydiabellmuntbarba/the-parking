package presentation.user;

import business.Notification;
import business.ParkingManager;
import business.ParkingManager.EntryResult;
import business.SessionManager;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Controller per la pantalla d'entrada de vehicles. Gestiona la validació de la matricula,
 * el tipus de vehicle i crida el ParkingManager per processar l'entrada.
 */
public class ParkingController implements ActionListener {

    private final ParkingManager parkingManager;
    private final SessionManager sessionManager;
    private final IntroduceVehicle view;
    private final Runnable onEntryCompleted;

    /**
     * Crea el controller d'entrada de vehicles sense callback de refresc.
     * @param parkingManager manager per processar l'entrada
     * @param sessionManager manager per obtenir l'id de l'usuari actiu
     * @param view vista del formulari d'entrada
     */
    public ParkingController(ParkingManager parkingManager, SessionManager sessionManager, IntroduceVehicle view) {
        this(parkingManager, sessionManager, view, null);
    }

    /**
     * Crea el controller d'entrada de vehicles.
     * @param parkingManager manager per processar l'entrada a la bbdd
     * @param sessionManager manager per obtenir l'id de l'usuari actiu
     * @param view vista del formulari d'entrada
     * @param onEntryCompleted callback per refrescar la taula de places despres d'una entrada exitosa
     */
    public ParkingController(ParkingManager parkingManager, SessionManager sessionManager, IntroduceVehicle view,
                             Runnable onEntryCompleted) {
        this.parkingManager = parkingManager;
        this.sessionManager = sessionManager;
        this.view = view;
        this.onEntryCompleted = onEntryCompleted;
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (IntroduceVehicle.VEHICLE_COMMAND.equals(event.getActionCommand())) {
            processEntry();
        }
    }

    private void processEntry() {
        String plate = view.getPlate();
        String vehicleTypeValue = resolveVehicleTypeValue();

        if (plate.isEmpty()) {
            view.showError(Notification.EMPTY_FIELDS);
            return;
        }

        if (vehicleTypeValue == null) {
            view.showError("Please select a vehicle type.");
            return;
        }

        int idUser = sessionManager.getCurrentUserId();
        if (idUser == -1) {
            view.showError("No active session found.");
            return;
        }

        EntryResult result = parkingManager.processEntry(plate, vehicleTypeValue, idUser);

        if (result.isSuccess()) {
            view.showSuccess("Vehicle parked successfully in space " + result.getSpaceId() + ".");
            if (onEntryCompleted != null) {
                onEntryCompleted.run();
            }
            view.closeView();
        } else {
            if (result.getMessage() != null) {
                view.showError(result.getMessage());
            } else {
                view.showError("Could not process the vehicle entry.");
            }
        }
    }

    private String resolveVehicleTypeValue() {
        try {
            Object result = view.getClass().getMethod("getVehicleType").invoke(view);
            if (result == null) {
                return null;
            }
            return result.toString();
        } catch (ReflectiveOperationException ex) {
            return null;
        }
    }
}