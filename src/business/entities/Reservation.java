package business.entities;

/**
 * Entitat que representa una reserva d'una plaça d'aparcament per un usuari.
 * Guarda la relació entre un vehicle, un usuari i una plaça concreta.
 */
public class Reservation {

    private int idReservation;
    private int idVehicle;
    private int idUser;
    private int numberSpot;
    private boolean cancelledByAdmin;

    /** Constructor buit necessari per la serialitzacio. */
    public Reservation() {}

    /**
     * Crea una nova reserva amb el vehicle, usuari i plaça indicats.
     * @param idVehicle id del vehicle que fa la reserva
     * @param idUser id de l'usuari propietari de la reserva
     * @param numberSpot numero de la plaça reservada
     */
    public Reservation(int idVehicle, int idUser, int numberSpot) {
        this.idVehicle   = idVehicle;
        this.idUser      = idUser;
        this.numberSpot  = numberSpot;
        this.cancelledByAdmin = false;
    }

    //public int getIdReservation()               { return idReservation; }
    //public void setIdReservation(int id)        { this.idReservation = id; }

    /**
     * @return {@code int} amb l'ID del vehicle per al qual s'ha fet la {@code Reservation}
     */
    public int getIdVehicle()                   { return idVehicle; }

    /**
     * Registra el vehicle associat a la {@code Reservation}
     * @param idVehicle ID del vehicle que es vol associar a la reserva.
     */
    public void setIdVehicle(int idVehicle)     { this.idVehicle = idVehicle; }

    /**
     * @return {@code int} amb la ID de l'usuari associat a aquesta {@code Reservation}
     */
    public int getIdUser()                      { return idUser; }

    /**
     * Registra l'usuari associat a la {@code Reservation}
     * @param idUser ID de l'usuari que es vol associar a aquesta reserva.
     */
    public void setIdUser(int idUser)           { this.idUser = idUser; }

    /**
     * @return {@code int} corresponent al numero de la plaça de parking associada a aquesta {@code Reservation}
     */
    public int getNumberSpot()                  { return numberSpot; }

    /**
     * Registra la plaça de parking associada a aquesta {@code Reservation}
     * @param numberSpot numero de la plaça de parking que es vol associar a la reserva
     */
    public void setNumberSpot(int numberSpot)   { this.numberSpot = numberSpot; }

    //public boolean isCancelledByAdmin()         { return cancelledByAdmin; }
    //public void setCancelledByAdmin(boolean b)  { this.cancelledByAdmin = b; }
}
