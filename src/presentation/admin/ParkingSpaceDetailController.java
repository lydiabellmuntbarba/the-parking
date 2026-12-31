package presentation.admin;

import business.SessionManager;
import business.SpaceManager;

import javax.swing.*;
import java.awt.*;

/**
 * Controller per la vista de detall d'una plaça concreta. S'obre quan l'admin fa doble-click
 * a una fila del dashboard i permet veure informació de la plaça i cancelar reserves.
 */
public class ParkingSpaceDetailController {

    private SpaceManager spaceManager;
    private SessionManager sessionManager;
    private ParkingSpaceDetailView vistaDetall;

    private int numPlaca; // el numero de la placa que estem mirant

    // callback per avisar al dashboard quan es cancela una reserva
    private Runnable onReservaCancelladaCallback;


    /**
     * Crea el controller i carrega les dades de la plaça indicada.
     * @param spaceManager manager per obtenir les dades de la plaça
     * @param sessionManager manager de sessio per comprobar si es admin
     * @param frameParent frame pare per posicionar el dialeg
     * @param numPlaca numero de la plaça de la qual es vol veure el detall
     */
    public ParkingSpaceDetailController(SpaceManager spaceManager, SessionManager sessionManager, Frame frameParent, int numPlaca) {
        this.spaceManager = spaceManager;
        this.sessionManager = sessionManager;
        this.numPlaca = numPlaca;

        vistaDetall = new ParkingSpaceDetailView(frameParent);

        carregarDades();

        // afegim el listener del boto de cancelar
        vistaDetall.getBotoCancellaReserva().addActionListener(e -> cancellarReserva());
    }

    // carrega i mostra totes les dades de la placa
    private void carregarDades() {
        Object[] dades = spaceManager.getSpaceDetails(numPlaca);

        if (dades == null) {
            // no hauria de passar pero per si de cas
            JOptionPane.showMessageDialog(vistaDetall, "No s'han trobat dades per la placa " + numPlaca, "Error", JOptionPane.ERROR_MESSAGE);
            vistaDetall.dispose();
            return;
        }

        // format que retorna spaceManager: [numberSpot, floor, type, available, reserved, plate]
        int pis = (int) dades[1];
        String tipus = (String) dades[2];
        boolean lliure = (boolean) dades[3];
        boolean reservada = (boolean) dades[4];

        vistaDetall.mostrarDades(numPlaca, pis, tipus, lliure, reservada);

        if (reservada) {
            String nomUser = spaceManager.getReservingUserName(numPlaca);
            vistaDetall.mostrarInfoReserva(nomUser);
            // el boto de cancelar nomes el veu l'admin
            vistaDetall.mostrarBotoCancellaReserva(sessionManager.isAdmin());
        } else {
            vistaDetall.mostrarInfoReserva(null);
            vistaDetall.mostrarBotoCancellaReserva(false);
        }
    }

    // gestiona el boto de cancelar reserva
    private void cancellarReserva() {
        // demanem confirmacio per evitar accidents
        int resp = JOptionPane.showConfirmDialog(
            vistaDetall,
            "Segur que vols cancelar la reserva de la placa " + numPlaca + "?",
            "Confirmar cancelacio",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (resp != JOptionPane.YES_OPTION) return;

        String error = spaceManager.cancelReservationForSpot(numPlaca);

        if (error != null) {
            JOptionPane.showMessageDialog(vistaDetall, error, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(vistaDetall, "Reserva de la placa " + numPlaca + " cancelada correctament", "Exit", JOptionPane.INFORMATION_MESSAGE);

        // avisem al dashboard per que refresqui la taula
        if (onReservaCancelladaCallback != null) {
            onReservaCancelladaCallback.run();
        }

        vistaDetall.dispose();
    }

    /**
     * Mostra el dialeg de detall. Es modal, bloqueja fins que l'admin el tanca.
     */
    public void mostrar() {
        vistaDetall.setVisible(true);
    }

    /**
     * Estableix el callback que s'executa quan l'admin cancela una reserva des d'aquesta vista.
     * @param callback accio a executar despres de la cancelació (normalment refrescar el dashboard)
     */
    public void setOnReservaCancelladaCallback(Runnable callback) {
        this.onReservaCancelladaCallback = callback;
    }

}
