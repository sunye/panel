package capstone.core.service.exception;

public class NoGitLabProjectConfiguredException extends RuntimeException {
    public NoGitLabProjectConfiguredException (Long id) {
        super("No gitlab project for lab Evaluation with id " + id);
    }
}
