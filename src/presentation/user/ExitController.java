package presentation.user;

import business.SpaceManager;
import business.SessionManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Controller per la seccio de sortida de vehicles del dashboard d'usuari.
 * Allibera la plaça corresponent a la matricula introduida i avisa la UI per refrescar.
 */
public class ExitController implements ActionListener {

    private final ExitView view;
    private final SpaceManager spaceManager;
    private final SessionManager sessionManager;
    private final Runnable onExitCompleted;  // callback per refrescar la taula despres de sortir

    /**
     * Crea el controller de sortida de vehicles.
     * @param view vista amb el camp de matricula i els missatges de sortida
     * @param spaceManager manager per alliberar la plaça
     * @param onExitCompleted callback per refrescar la taula de places despres de la sortida
     */
    public ExitController(ExitView view, SpaceManager spaceManager, Runnable onExitCompleted) {
        this(view, spaceManager, null, onExitCompleted);
    }

    /**
     * Crea el controller de sortida de vehicles.
     * @param view vista amb el camp de matricula i els missatges de sortida
     * @param spaceManager manager per alliberar la plaça
     * @param sessionManager manager de sessio per validar la propietat del vehicle
     * @param onExitCompleted callback per refrescar la taula de places despres de la sortida
     */
    public ExitController(ExitView view, SpaceManager spaceManager, SessionManager sessionManager, Runnable onExitCompleted) {
        this.view = view;
        this.spaceManager = spaceManager;
        this.sessionManager = sessionManager;
        this.onExitCompleted = onExitCompleted;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getActionCommand().equals(ExitView.EXIT_VEHICLE_COMMAND)) {
            processarSortida();
        }
    }

    private void processarSortida() {
        String plate = view.getPlate();

        if (plate.isEmpty()) {
            // si no posen matricula mostrem error
            view.showErrorMessage();
            return;
        }

        int currentUserId = sessionManager != null ? sessionManager.getCurrentUserId() : -1;
        String error = spaceManager.releaseOccupiedSpace(plate.toUpperCase(), currentUserId);

        if (error == null) {
            view.showSuccessMessage();
            view.clearPlateText();
            // refresquem la taula de places per que es vegi el canvi
            if (onExitCompleted != null) {
                onExitCompleted.run();
            }
        } else {
            view.showErrorMessage(error);
        }
    }
}
