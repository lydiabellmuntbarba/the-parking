package business;

import java.util.Random;

/**
 * Representa un vehicle simulat pel TrafficSimulator.
 * Cada bot te una matricula generada aleatoriament i una plaça assignada.
 */
public class Bot {

    private final String matricula;
    private final int numPlaca;

    private static final Random random = new Random();

    /**
     * Crea un bot amb la matricula i plaça indicades.
     * @param matricula matricula del vehicle simulat (format BOT-XXXX)
     * @param numPlaca numero de la plaça on esta aparcat el bot
     */
    public Bot(String matricula, int numPlaca) {
        this.matricula = matricula;
        this.numPlaca = numPlaca;
    }

    /**
     * Crea un bot amb matricula aleatoria i l'assigna a la plaça indicada.
     * @param numPlaca numero de la plaça on aparcarà el bot
     * @return un Bot nou amb matricula tipus BOT-XXXX
     */
    public static Bot crearAleatori(int numPlaca) {
        return new Bot(generarMatricula(), numPlaca);
    }

    /**
     * Genera una matricula aleatoria amb el format BOT-XXXX per distingir els vehicles simulats dels reals.
     * @return String amb la matricula generada
     */
    public static String generarMatricula() {
        int num = random.nextInt(9000) + 1000;
        return "BOT-" + num;
    }

    /**
     * @return {@code String} amb la matrícula del {@code Bot}
     */
    public String getMatricula() { return matricula; }

    /**
     * @return {@code int} amb el numero de la plaça on ha aparcat el {@code Bot}
     */
    public int getNumPlaca()     { return numPlaca; }
}
