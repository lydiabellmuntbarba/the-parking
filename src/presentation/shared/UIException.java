package presentation.shared;

/**
 * Excepcio personalitzada per errors que es produeixen a la capa de presentació.
 */
public class UIException extends RuntimeException {

	/**
	 * Crea una excepcio de presentacio amb el missatge indicat.
	 * @param message descripcio de l'error
	 */
	public UIException(String message) {

	}

	/**
	 * Crea una excepcio de presentacio amb missatge i causa original.
	 * @param message descripcio de l'error
	 * @param cause excepcio original que ha causat aquest error
	 */
	public UIException(String message, Throwable cause) {

	}

}
