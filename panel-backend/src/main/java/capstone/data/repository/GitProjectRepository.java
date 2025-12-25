package capstone.data.repository;

import capstone.core.entity.labevaluation.GitProject;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Repository pour gérer les projets GitLab
 */
@ApplicationScoped
public class GitProjectRepository implements PanacheRepository<GitProject> {
    public GitProject findByGitProjectId(Integer gitProjectId) {
        return find("gitProjectId", gitProjectId).firstResult();
    }
}
