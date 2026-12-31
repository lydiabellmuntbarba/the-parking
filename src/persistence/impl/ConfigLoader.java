package persistence.impl;

import com.google.gson.Gson;
import java.io.FileReader;

/**
 * Carrega la configuració de l'aplicació des del fitxer config.json de l'arrel del projecte.
 * Utilitza la llibreria Gson per parsejar el JSON a un objecte ConfigDB.
 */
public class ConfigLoader {
    /**
     * Llegeix el fitxer config.json i retorna un objecte ConfigDB amb totes les dades.
     * @return ConfigDB amb la configuració, o {@code null} si no s'ha pogut llegir el fitxer
     */
    public static ConfigDB loadConfig() {
        try {
            Gson gson = new Gson();
            FileReader reader = new FileReader("config.json");
            return gson.fromJson(reader, ConfigDB.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
