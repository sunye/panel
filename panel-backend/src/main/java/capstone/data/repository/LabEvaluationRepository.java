package capstone.data.repository;

import capstone.core.entity.labevaluation.LabEvaluation;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class LabEvaluationRepository implements PanacheRepository<LabEvaluation> {
}
