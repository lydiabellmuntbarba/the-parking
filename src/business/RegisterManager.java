package business;

/**
 * S'ocupa de validar les dades del formulari de registre d'un usuari nou.
 * Comprova que el nom, email, contrasenya i confirmacio compleixin els requisits.
 */
public class RegisterManager {
    /**
     * Valida les dades del formulari de registre. Comproba camps buits, format del email,
     * coincidencia de contrasenyes i que la contrasenya tingui com a minim 8 caracters, majuscules, minuscules i numeros.
     * @param username nom d'usuari introduit
     * @param email correu electronic introduit
     * @param password contrasenya introduida
     * @param repeatPassword confirmació de la contrasenya
     * @return "OK" si tot es correcte, o un missatge d'error si hi ha algun problema
     */
    public String validateUser(String username, String email, String password, String repeatPassword) {
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || repeatPassword.isEmpty()) {
            return Notification.EMPTY_FIELDS;
        }

        if (!email.contains("@") || !email.contains(".")) {
            return Notification.INVALID_EMAIL;
        }

        if (!password.equals(repeatPassword)) {
            return Notification.PASSWORDS_NOT_MATCH;
        }

        if (password.length() < 8) {
            return Notification.PASSWORD_SHORT;
        }

        if (!containsUppercase(password) || !containsLowercase(password) || !containsNumber(password)) {
            return Notification.PASSWORD_WEAK;
        }

        return "OK";
    }

    private boolean containsUppercase(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (c >= 'A' && c <= 'Z') {
                return true;
            }
        }
        return false;
    }

    private boolean containsLowercase(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (c >= 'a' && c <= 'z') {
                return true;
            }
        }
        return false;
    }

    private boolean containsNumber(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (c >= '0' && c <= '9') {
                return true;
            }
        }
        return false;
    }
}
