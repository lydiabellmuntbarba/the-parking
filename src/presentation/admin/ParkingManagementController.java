package presentation.admin;

import business.SpaceManager;

import javax.swing.*;
import java.util.List;


/**
 * Controller per la pantalla de gestio de places (crear, editar, eliminar).
 * Connecta la vista ParkingManagementView amb la logica del SpaceManager.
 */
public class ParkingManagementController {

    private SpaceManager spaceManager;
    private ParkingManagementView vista;

    // el pare ens passa aquest callback per saber quan hi ha canvis
    private Runnable onCanviCallback;


    /**
     * Crea el controller i inicialitza els listeners dels botons de la vista.
     * @param spaceManager manager per les operacions sobre les places
     * @param vista vista que conte els components de gestio de places
     */
    public ParkingManagementController(SpaceManager spaceManager, ParkingManagementView vista) {

        this.spaceManager = spaceManager;
        this.vista = vista;
        // registrem els listeners dels botons
        initListeners();
        // carreguem les places al iniciar
        recarregarTaula();
    }


    // conectamos los botones con sus acciones
    private void initListeners() {
        vista.getBotoCrea().addActionListener(e -> handleCrear());
        vista.getBotoEdita().addActionListener(e -> handleEditar());
        vista.getBotoElimina().addActionListener(e -> handleEliminar());
        vista.getBotoTorna().addActionListener(e -> {
            if (onCanviCallback != null) {
                onCanviCallback.run();
            }
        });
    }


    private void handleCrear() {
        String[] dades = vista.getDadesFormulari();
        String strNum = dades[0];
        String strPis = dades[1];
        String tipusVehicle = dades[2];

        if (strNum.isEmpty() || strPis.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Has d'omplir tots els camps", "Error de validacio", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int numPlaca, numPis;
        try {
            numPlaca = Integer.parseInt(strNum);
            numPis = Integer.parseInt(strPis);
        } catch (NumberFormatException ex) {
            // el numero i el pis han de ser enters, si no peta
            JOptionPane.showMessageDialog(vista, "El numero de placa i el pis han de ser enters", "Error de validacio", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String error = spaceManager.createSpace(numPlaca, numPis, tipusVehicle);
        if (error != null) {
            JOptionPane.showMessageDialog(vista, error, "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(vista, "Placa " + numPlaca + " creada correctament!", "Exit", JOptionPane.INFORMATION_MESSAGE);
            vista.netejaFormulari();
            recarregarTaula();
            if (onCanviCallback != null) onCanviCallback.run();
        }
    }

    private void handleEditar() {
        int numSeleccionat = vista.getSpotSeleccionat();

        if (numSeleccionat == -1) {
            JOptionPane.showMessageDialog(vista, "Primer selecciona una placa de la taula", "Avis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] dades = vista.getDadesFormulari();
        String strPis = dades[1];
        String tipusVehicle = dades[2];

        if (strPis.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Has d'omplir el camp de pis", "Error de validacio", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int numPis;
        try {
            numPis = Integer.parseInt(strPis);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "El pis ha de ser un enter", "Error de validacio", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String error = spaceManager.editSpace(numSeleccionat, numPis, tipusVehicle);
        if (error != null) {
            JOptionPane.showMessageDialog(vista, error, "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(vista, "Placa " + numSeleccionat + " actualitzada!", "Exit", JOptionPane.INFORMATION_MESSAGE);
            vista.netejaFormulari();
            recarregarTaula();
        }
    }

    private void handleEliminar() {
        int numSeleccionat = vista.getSpotSeleccionat();

        if (numSeleccionat == -1) {
            JOptionPane.showMessageDialog(vista, "Primer selecciona una placa de la taula", "Avis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // demanem confirmacio per evitar que s'eliminin places per accident
        int resp = JOptionPane.showConfirmDialog(vista,
            "Segur que vols eliminar la placa " + numSeleccionat + "?\nAquesta accio no es pot desfer.",
            "Confirmar eliminacio", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (resp != JOptionPane.YES_OPTION) return;

        String error = spaceManager.deleteSpace(numSeleccionat);
        if (error != null) {
            JOptionPane.showMessageDialog(vista, error, "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(vista, "Placa " + numSeleccionat + " eliminada", "Exit", JOptionPane.INFORMATION_MESSAGE);
            vista.netejaFormulari();
            recarregarTaula();
            if (onCanviCallback != null) onCanviCallback.run();
        }
    }

    // tornem a carregar la taula despres de qualsevol canvi
    private void recarregarTaula() {
        List<Object[]> llista = spaceManager.getAllSpaces();
        if (llista != null) {
            vista.carregarPlaces(llista);
        }
    }

    /**
     * Estableix el callback que s'executa quan es fa algun canvi a les places (crear, editar o eliminar).
     * @param callback accio a executar despres de cada canvi
     */
    public void setOnCanviCallback(Runnable callback) {
        this.onCanviCallback = callback;
    }

}
