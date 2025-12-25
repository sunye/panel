package capstone.data.repository;

import capstone.core.entity.studentgroup.StudentGroup;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * Repository pour gérer les groupes d'étudiants
 */
@ApplicationScoped
public class StudentGroupRepository implements PanacheRepository<StudentGroup> {
    
    /**
     * Trouve tous les groupes d'étudiants pour une évaluation donnée
     * @param labEvaluationId ID de l'évaluation pratique
     * @return Liste des groupes d'étudiants
     */
    public List<StudentGroup> findByLabEvaluationId(Long labEvaluationId) {
        return list("labEvaluation.id", labEvaluationId);
    }
    
    /**
     * Trouve un groupe par son nom
     * @param name Nom du groupe
     * @return Le groupe trouvé ou null
     */
    public StudentGroup findByName(String name) {
        return find("name", name).firstResult();
    }
}
