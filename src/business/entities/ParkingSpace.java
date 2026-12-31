package business.entities;

/**
 * Entitat que representa una plaça d'aparcament del sistema.
 * Conte tota la informació d'una plaça: id, pis, tipus de vehicle, estat i matricula.
 */
public class ParkingSpace {

	private int id;

	private String code;

	private int floor;

	private String licensePlate;

	private VehicleType vehicleType;

	private SpaceStatus status;

	// camp per saber si esta reservada o no
	private boolean reserved;

	/**
	 * Crea una plaça nova amb les dades basiques. S'inicialitza com a lliure i sense reserva.
	 * @param id numero identificador de la plaça
	 * @param code codi de la plaça (normalment igual que l'id)
	 * @param floor pis on es troba la plaça
	 * @param vehicleType tipus de vehicle que hi cap
	 */
	public ParkingSpace(int id, String code, int floor, VehicleType vehicleType) {
		this.id = id;
		this.code = code;
		this.floor = floor;
		this.vehicleType = vehicleType;
		// una plaça nova es sempre buida i sense reserva
		this.status = SpaceStatus.VACANT;
		this.reserved = false;
		this.licensePlate = null;
	}

	/**
	 * Constructor per quan recuperem una plaça de la base de dades amb totes les dades.
	 * @param id numero de la plaça
	 * @param floor pis de la plaça
	 * @param type tipus de vehicle en format String (CAR, MOTORCYCLE o LARGE_VEHICLE)
	 * @param available true si la plaça esta lliure (sense vehicle aparcat)
	 * @param reserved true si la plaça te una reserva activa
	 * @param plate matricula del vehicle aparcat o reservat, null si la plaça esta buida
	 */
	public ParkingSpace(int id, int floor, String type, boolean available, boolean reserved, String plate) {

        this.id = id;
		this.code = String.valueOf(id);
		this.floor = floor;
		// convertim el string a enum
		this.vehicleType = VehicleType.valueOf(type);

        if(available){
            this.status = SpaceStatus.VACANT;
        }else{
            this.status = SpaceStatus.OCCUPIED;
        }


		this.reserved = reserved;
		this.licensePlate = plate;
	}

	/**
	 * @return {@code int} amb l'ID d'aquest {@code ParkingSpace}
	 */
	public int getId() {
		return id;
	}

	/**
	 * @return {@code String} amb el codi d'aquest {@code ParkingSpace}
	 */
	public String getCode() {
		return code;
	}

	/**
	 * @return {@code int} amb la planta on està ubicat aquest {@code ParkingSpace}
	 */
	public int getFloor() {
		return floor;
	}

	/**
	 * Canvia la planta on està ubicat aquest {@code ParkingSpace}
	 * @param f Nova planta on estarà ubicat el {@code ParkingSpace}
	 */
	public void setFloor(int f) {
		this.floor = f;
	}

	/*Comentat perquè no es fa servir
	public VehicleType getVehicleType() {
		return vehicleType;
	}

	public void setVehicleType(VehicleType vt) {
		this.vehicleType = vt;
	}

	public SpaceStatus getStatus() {
		return status;
	}

	public void setStatus(SpaceStatus s) {
		this.status = s;
	}

	public String getLicensePlate() {
		return licensePlate;
	}

	public void setLicensePlate(String p) {
		this.licensePlate = p;
	}

	public boolean isVacant() {
		return status == SpaceStatus.VACANT;
	}
	*/

	/**
	 * @return {@code true} si la plaça està reservada, {@code false} en cas contrari
	 */
	public boolean isReserved() {
		return reserved;
	}

	/**
	 * Marca la plaça com a reservada o lliure
	 * @param r Indica si la plaça es marca com a reservada ({@code true}) o lliure ({@code false}).
	 */
	public void setReserved(boolean r) {
		this.reserved = r;
	}

}
