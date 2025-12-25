package capstone.core.service.exception.labevaluation;

public class LabEvaluationNotFoundException extends RuntimeException {
    public LabEvaluationNotFoundException (Long id) {
        super("Lab Evaluation with id " + id + " not found.");
    }
}
