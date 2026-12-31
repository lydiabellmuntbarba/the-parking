package business;

import persistence.interfaces.ISpaceDAO;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Simula periodicamente l'entrada i sortida de vehicles al parking.
 * Corre en un thread separat (daemon) per no bloquejar la UI.
 * La probabilitat d'entrada o sortida depen del nombre de places lliures no reservades.
 */
public class TrafficSimulator implements Runnable {

    private final ISpaceDAO spaceDAO;
    private final int maxDelay;   // delay maxim en segons (ve del config.json)
    private final Random random = new Random();

    private volatile boolean running = false;
    private Thread thread;

    // bots que estan aparats al parking en aquest moment
    private final List<Bot> botsActius = new ArrayList<>();

    // llista d'observers a qui avisem quan fem alguna accio
    private final List<SimulatorObserver> observers = new ArrayList<>();

    /**
     * Crea el simulador de transit.
     * @param spaceDAO DAO per accedir i modificar les places de la bbdd
     * @param maxDelay delay maxim en segons entre accions (ve del camp simulatedVehicleDelay del config.json)
     */
    public TrafficSimulator(ISpaceDAO spaceDAO, int maxDelay) {
        this.spaceDAO = spaceDAO;
        this.maxDelay = maxDelay;
    }

    // --- GESTIO OBSERVERS ---

    /**
     * Afegeix un observer que sera avissat cada cop que el simulador faci una accio.
     * @param observer classe que implementa SimulatorObserver
     */
    public void addObserver(SimulatorObserver observer) {
        observers.add(observer);
    }

    /**
     * Elimina tots els observers registrats. S'usa quan l'usuari fa logout per no mantenir
     * referencies a vistes velles que ja no existeixan.
     */
    public void clearObservers() {
        observers.clear();
    }

    // --- CONTROL DEL THREAD ---

    /**
     * Arranca el thread de simulació. Si ja esta en marxa no fa res.
     */
    public void start() {
        if (running) return;   // ja esta en marxa
        running = true;
        thread = new Thread(this);
        thread.setDaemon(true);   // daemon: s'atura sol quan es tanca l'app
        thread.start();
    }

    /**
     * Para el thread de simulació i interrump qualsevol espera activa.
     */
    public void stop() {
        running = false;
        if (thread != null) thread.interrupt();
    }

    /**
     * Indica si el simulador esta en marxa.
     * @return true si el thread esta actiu
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Implementació de la funció {@code run()} de la interfície {@code Runnable}
     */
    @Override
    public void run() {
        while (running) {
            try {
                // esperem un temps aleatori entre 1 i maxDelay segons
                int delay = random.nextInt(maxDelay) + 1;
                Thread.sleep(delay * 1000L);

                simulateAction();

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    // --- LOGICA DE SIMULACIO ---

    // decideix si simular entrada o sortida en funcio de places disponibles
    // synchronized per evitar problemes si es crida des de llocs diferents
    private synchronized void simulateAction() {
        int disponibles = spaceDAO.countAvailableUnreserved();
        int totals      = spaceDAO.countTotalUnreserved();

        if (totals == 0) return;   // no hi ha places sense reserva, no fem res

        // formula de l'enunciat: probabilitat d'entrada = places disponibles / places totals no reservades
        double probEntrada = (double) disponibles / totals;

        if (random.nextDouble() < probEntrada) {
            simularEntrada();
        } else {
            simularSortida();
        }

        // avisem la UI que alguna cosa ha canviat (grafic, taula de places...)
        notificarObservers();
    }

    private void simularEntrada() {
        // busquem qualsevol placa disponible i no reservada
        int numPlaca = spaceDAO.getAnyAvailableUnreservedSpot();
        if (numPlaca == -1) return;   // no n'hi ha cap de lliure

        Bot bot = Bot.crearAleatori(numPlaca);

        // actualitzem la BD: la placa passa a estar ocupada amb la matricula del bot
        spaceDAO.updateAvailability(numPlaca, false);
        spaceDAO.updatePlate(numPlaca, bot.getMatricula());

        botsActius.add(bot);
    }

    private void simularSortida() {
        if (botsActius.isEmpty()) return;   // no hi ha bots per sortir

        // triem un bot aleatori i el fem sortir
        int index = random.nextInt(botsActius.size());
        Bot bot   = botsActius.remove(index);

        // alliberem la placa a la BD
        spaceDAO.updateAvailability(bot.getNumPlaca(), true);
        spaceDAO.updatePlate(bot.getNumPlaca(), null);
    }

    private void notificarObservers() {
        for (SimulatorObserver obs : observers) {
            obs.onSimulacioActualitzada();
        }
    }
}
