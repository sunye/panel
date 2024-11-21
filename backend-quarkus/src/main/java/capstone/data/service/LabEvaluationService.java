package capstone.data.service;

import java.sql.Date;

public interface LabEvaluationService {
    Boolean renameLabEvaluation(Long id, String newName);

    Boolean updateLabEvaluationStartDate(Long id, Date newStartDate);

    Boolean updateLabEvaluationEndDate(Long id, Date newEndDate);
}
