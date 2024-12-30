package capstone.data.repository;

import capstone.core.entity.user.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;


public interface UsersRepository extends JpaRepository<Users, Long> {

    /**
     * Find a user similar to the one passed
     * @param user user to be find in repository
     * @return the user found, null if none
     */
    @Query("SELECT u FROM Users u WHERE u=?1")
    Users findByUser(Users user);

    /**
     * Find a user by his username
     * @param username username to be find in repository
     * @return the user found, null if none
     */
    @Query("SELECT u FROM Users u WHERE u.username=?1")
    Users findByUsername(String username);

    /**
     * Find a user by his token
     * @param token token to be find in repository
     * @return the user found, null if none
     */
    @Query("SELECT u FROM Users u WHERE u.token=?1")
    Users findByToken(String token);
}
