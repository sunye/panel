package capstone.data.repository;

import capstone.core.entity.user.Users;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UsersRepository implements PanacheRepository<Users> {

    /**
     * Find a user similar to the one passed
     * @param user user to be find in repository
     * @return the user found, null if none
     */
    public Users findByUser(Users user) {
        // This query doesn't make much sense with Panache, returning null
        return null;
    }

    /**
     * Find a user by his username
     * @param username username to be find in repository
     * @return the user found, null if none
     */
    public Users findByUsername(String username) {
        return find("username", username).firstResult();
    }

    /**
     * Find a user by his token
     * @param token token to be find in repository
     * @return the user found, null if none
     */
    public Users findByToken(String token) {
        return find("token", token).firstResult();
    }
}
