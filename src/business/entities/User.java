package business.entities;

/**
 * Entitat que representa un usuari registrat al sistema.
 * Guarda les dades basiques: id, nom, email, contrasenya i rol.
 */
public class User {
    private int id;
    private String username;
    private String email;
    private String passwordHash;
    private String role;

    /**
     * Crea un usuari amb les seves dades principals.
     * @param id id unic de l'usuari a la base de dades
     * @param username nom d'usuari
     * @param email correu electronic de l'usuari
     * @param passwordHash contrasenya (guardada tal com ve de la bbdd)
     */
    public User(int id, String username, String email, String passwordHash) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = null;
    }

    /**
     * @return ID del {@code User}
     */
    public int getId() {
        return id;
    }

    /**
     * @return {@code String} amb el nom d'usuari del {@code User}
     */
    public String getUsername() {
        return username;
    }

    /*
    public String getEmail() {
        return email;
    }
    public String getPasswordHash() {
        return passwordHash;
    }
    */

    /**
     * @return {@code String} amb el rol de l'usuari. Val {@code "user"} o {@code "admin"}
     */
    public String getRole() {
        return role;
    }

    /**
     * Assigna el rol de l'usuari (usuari/admin)
     * @param role Rol que es vol assignar. {@code "user"} o "{@code "admin"}
     */
    public void setRole(String role) {
        this.role = role;
    }
}