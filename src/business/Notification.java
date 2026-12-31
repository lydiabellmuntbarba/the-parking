package business;

/**
 * Classe de constants amb els missatges d'error i exit que s'utilitzen a la UI.
 * Centralitza tots els textos per no repetir-los per tot el codi.
 */
public class Notification {
    public static final String EMPTY_FIELDS = "All fields are required.";
    public static final String INVALID_EMAIL = "Invalid email.";
    public static final String PASSWORDS_NOT_MATCH = "Passwords do not match.";
    public static final String PASSWORD_SHORT = "Password must have at least 8 characters.";
    public static final String PASSWORD_WEAK = "Password must contain uppercase, lowercase and a number.";
    public static final String USER_EXISTS = "User or email already exists.";
    public static final String LOGIN_ERROR = "Incorrect username/email or password.";
    public static final String DB_ERROR = "Database error.";

    // --- SUCCESS ---
    public static final String REGISTER_SUCCESS = "Account created successfully.";
    public static final String LOGIN_SUCCESS = "Login successful.";


    // public Notification() {}
}
