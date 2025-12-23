package capstone.core.service;



import capstone.controller.credentials.UserCredentials;
import capstone.core.entity.user.Users;
import capstone.core.entity.teachingunit.TeachingUnit;
import capstone.core.entity.user.UserRole;
import capstone.core.service.exception.teachingunit.TeachingUnitNotFoundException;
import capstone.core.service.exception.user.UserNotFoundException;
import capstone.core.service.exception.user.UsernameAlreadyExistsException;

import java.util.Collection;
import java.util.List;

public interface UsersService {

    /**
     * Check the password of the user 'username'
     * @param username, username of user to be checked
     * @param password, password to be checked
     * @return true if the password is correct, false otherwise
     * @throws UserNotFoundException if username does not correspond to any user
     */
    Boolean checkPassword(String username, String password);


    /**
     * Store a teacher in the repository and give him ADMIN and TEACHER role
     * @param user, credentials of the teacher to be stored
     * @return the saved teacher
     * @throws UsernameAlreadyExistsException if an account with the same username already exists
     */
    Users saveTeacher(UserCredentials user);

    /**
     * Store a student in the repository if he is not already stored and give him STUDENT role
     * @param user student to be stored
     * @return the saved student
     */
    Users saveStudent(UserCredentials user);

    /**
     * Retrieve all the users in the repository
     * @return A list composed of the users of the repository
     */
    List<Users> findAll();

    /**
     * Change the password of a user
     * @param username, username of the user whose password is to be changed
     * @param newPassword, the new password
     * @throws UserNotFoundException if username does not correspond to any user
     */
    void changePassword(String username, String newPassword);

    /**
     * Find a user by his username
     * @param username username to be found
     * @return The user found, null if none
     * @throws UserNotFoundException if username does not correspond to any user
     */
    Users findByUsername(String username);

    /**
     * Find a user by his token
     * @param token token to be found
     * @return The user found, null if none
     */
    Users findByToken(String token);

    /**
     * Add a user to a teaching unit (do nothing if the user is already in the teaching unit).
     * @param username, username of the user to be added in the teaching unit
     * @param code, code of the teaching unit
     * @throws UserNotFoundException if username does not correspond to any user
     * @throws TeachingUnitNotFoundException if code does not correspond to any teaching unit
     */
    void addUserToTeachingUnit(String username, String code);

    /**
     * Remove a user from a teaching unit (do nothing if the user is not in the teaching unit).
     * @param username, username of the user to be removed from the teaching unit
     * @param code, code of the teaching unit
     * @throws UserNotFoundException if username does not correspond to any user
     * @throws TeachingUnitNotFoundException if code does not correspond to any teaching unit
     */
    void removeUserFromTeachingUnit(String username, String code);

    /**
     * Retrieves all teaching units in which there is the user username
     * @param username, username of the user whose teaching units are to be retrieved
     * @return all teaching units in which there is the user username
     * @throws UserNotFoundException if username does not correspond to any user
     */
    Collection<TeachingUnit> getTeachingUnits(String username);

    /**
     * Update the role of a user
     * @param username, the username of the user whose roles are to be updated
     * @param roles, the roles we want to give to the user
     * @throws UserNotFoundException if username does not correspond to any user
     */
    void updateUserRole(String username, List<UserRole> roles);

    /**
     * Register several students in a teaching unit by creating an account
     * for them (using the student number and a default password) if they don't already have one.
     * @param users, the students you want to register in the teaching unit
     * @param code, the code of the teaching unit
     * @throws TeachingUnitNotFoundException if code does not correspond to any teaching unit
     */
    void saveStudentsWithTeachingUnit(Collection<UserCredentials> users, String code);

    /**
     * Generates a JWT (JSON Web Token) for the given user.
     *
     * <p>The token includes the following claims:
     * <ul>
     *   <li><b>issuer</b>: The identity of the token issuer.</li>
     *   <li><b>upn</b>: The username of the user.</li>
     *   <li><b>groups</b>: The roles or permissions associated with the user.</li>
     *   <li><b>exp</b>: The token expiration time (in seconds).</li>
     * </ul>
     *
     * @param user the user for whom the token is generated
     * @return a signed JWT as a string
     * @throws Exception if there is an error generating or signing the token
     */
    String generateJwtToken(Users user) throws Exception;

    /**
     * Change the token of the user username
     * @param username, the user whose token is to be changed
     * @param newToken, the new token
     * @throws UserNotFoundException if username does not correspond to any user
     */
    void changeToken(String username, String newToken);

    /**
     * Update the GitLab token and username for a user
     * @param username, the user whose GitLab credentials are to be updated
     * @param gitlabToken, the new GitLab token
     * @param gitlabUsername, the GitLab username
     * @throws UserNotFoundException if username does not correspond to any user
     */
    void updateGitLabToken(String username, String gitlabToken, String gitlabUsername);

    /**
     * Find a user by username (alias for findByUsername)
     * @param username username to be found
     * @return The user found
     * @throws UserNotFoundException if username does not correspond to any user
     */
    Users findUserByUsername(String username);
}
