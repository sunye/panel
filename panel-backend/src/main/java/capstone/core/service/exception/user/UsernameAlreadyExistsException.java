package capstone.core.service.exception.user;

public class UsernameAlreadyExistsException extends RuntimeException {
    public UsernameAlreadyExistsException(String username) {
        super("An account with this username already exists: " + username);
    }
}

