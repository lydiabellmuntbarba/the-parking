package persistence.impl;

/**
 * Representa la configuració carregada del fitxer config.json.
 * Conte les dades de connexió a la base de dades i els parametres de l'aplicació.
 */
public class ConfigDB {
    private String dbHost;
    private int dbPort;
    private String dbName;
    private String dbUser;
    private String dbPassword;
    private String adminPassword;
    private int vehicleEntryTime;
    private int simulatedVehicleDelay;   // delay maxim en segons per al simulador de transit

    /**
     * @return {@code String} amb la contrasenya d'admin emmagatzemada a {@code config.json}
     */
    public String getAdminPassword()                { return adminPassword; }
    //public void setAdminPassword(String p)          { this.adminPassword = p; }
    //public int getVehicleEntryTime()                { return vehicleEntryTime; }
    //public void setVehicleEntryTime(int t)          { this.vehicleEntryTime = t; }

    /**
     * @return {@code int} amb el màxim delay en segons per al simulador de transit
     */
    public int getSimulatedVehicleDelay()           { return simulatedVehicleDelay; }
    //public void setSimulatedVehicleDelay(int d)     { this.simulatedVehicleDelay = d; }

    /**
     * @return host de la base de dades
     */
    public String getDbHost()                  { return dbHost; }
    //public void setDbHost(String h)            { this.dbHost = h; }

    /**
     * @return port de la base de dades
     */
    public int getDbPort()                     { return dbPort; }
    //public void setDbPort(int p)               { this.dbPort = p; }

    /**
     * @return nom de la base de dades
     */
    public String getDbName()                  { return dbName; }
    //public void setDbName(String n)            { this.dbName = n; }

    /**
     * @return nom d'usuari de la base de dades
     */
    public String getDbUser()                  { return dbUser; }
    //public void setDbUser(String u)            { this.dbUser = u; }

    /**
     * @return contrasenya de la base de dades
     */
    public String getDbPassword()              { return dbPassword; }
    //public void setDbPassword(String p)        { this.dbPassword = p; }
}
