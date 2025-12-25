package capstone.core.service.exception.labevaluation;

public class NoGitLabProjectConfiguredException extends RuntimeException {
    public NoGitLabProjectConfiguredException (Long id) {
        super("No gitlab project for lab Evaluation with id " + id);
    }
}
