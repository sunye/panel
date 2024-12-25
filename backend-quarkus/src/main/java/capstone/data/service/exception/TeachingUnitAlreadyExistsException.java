package capstone.data.service.exception;

public class TeachingUnitAlreadyExistsException extends RuntimeException {
    public TeachingUnitAlreadyExistsException(String code) {
        super("A teaching unit with this code already exists: " + code);
    }
}
