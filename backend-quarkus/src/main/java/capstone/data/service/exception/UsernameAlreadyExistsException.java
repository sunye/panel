package capstone.data.service.exception;

public class UsernameAlreadyExistsException extends RuntimeException {
    public UsernameAlreadyExistsException(String username) {
        super("Un compte avec ce nom d'utilisateur existe déjà : " + username);
    }
}

