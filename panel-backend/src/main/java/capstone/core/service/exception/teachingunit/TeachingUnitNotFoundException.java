package capstone.core.service.exception.teachingunit;

public class TeachingUnitNotFoundException extends RuntimeException {
    public TeachingUnitNotFoundException (String code) {
        super("Teaching Unit with code " + code + " not found.");
    }
}
