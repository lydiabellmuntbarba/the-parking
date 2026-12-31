package persistence.interfaces;

import business.entities.User;
import java.sql.SQLException;

/**
 * Interficie DAO per les operacions d'usuari a la base de dades.
 * Defineix les operacions CRUD i de validació per la taula user.
 */
public interface IUserDAO {
    /**
     * Insereix un nou usuari a la base de dades.
     * @param password contrasenya de l'usuari
     * @param role rol de l'usuari ("user")
     * @param state estat del compte (true = actiu)
     * @param name nom d'usuari
     * @param email correu electronic
     * @return true si s'ha inserit correctament
     * @throws SQLException si hi ha un error de base de dades
     */
    boolean addUser(String password, String role, boolean state,
                    String name, String email) throws SQLException;

    /**
     * Busca l'id d'un usuari pel seu nom.
     * @param name nom d'usuari
     * @return id de l'usuari, o -1 si no existeix
     */
    int getUserIdByName(String name);

    /**
     * Retorna el rol d'un usuari pel seu nom.
     * @param name nom d'usuari
     * @return rol ("user"), o null si no existeix
     */
    String getRoleUser(String name);

    /**
     * Valida les credencials de login. Accepta nom d'usuari o email.
     * @param credential nom d'usuari o email
     * @param password contrasenya
     * @return id de l'usuari si les credencials son correctes, o -1 si no ho son
     */
    int validateLogin(String credential, String password);

    /**
     * Elimina un usuari de la base de dades.
     * @param idUser id de l'usuari a eliminar
     * @return true si s'ha eliminat
     */
    boolean deleteUser(int idUser);

    /**
     * Retorna el nom d'usuari a partir del seu id.
     * @param idUser id de l'usuari
     * @return nom d'usuari, o null si no existeix
     */
    String getUserNameById(int idUser);

    /**
     * Retorna l'entitat User completa a partir del seu id.
     * @param idUser id de l'usuari
     * @return objecte User, o null si no existeix
     */
    User getUserById(int idUser);

    /**
     * Comproba si ja existeix un usuari amb el nom o email indicats.
     * @param name nom d'usuari
     * @param email correu electronic
     * @return true si ja existeix un usuari amb aquell nom o email
     */
    boolean existsUser(String name, String email);
}
