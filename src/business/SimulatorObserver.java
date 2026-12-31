package business;

/**
 * Interficie observer per el simulador de transit.
 * Les classes que vulguin rebre avis quan el simulador fa una accio han d'implementar aquest metode.
 */
public interface SimulatorObserver {
    /**
     * Es crida cada vegada que el simulador fa una entrada o sortida d'un vehicle.
     * S'utilitza per actualitzar la taula de places i el grafic d'ocupacio.
     */
    void onSimulacioActualitzada();
}
