package capstone.data.repository;

import capstone.core.entity.labevaluation.LabEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LabEvaluationRepository extends JpaRepository<LabEvaluation, Long> {
}
