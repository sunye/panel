package capstone.data.repository;

import capstone.core.entity.gitlab.GitLabGroup;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Repository pour gérer les groupes GitLab
 */
@ApplicationScoped
public class GitLabGroupRepository implements PanacheRepository<GitLabGroup> {
    
    /**
     * Trouve un groupe GitLab par son ID GitLab
     * @param gitlabGroupId ID du groupe dans GitLab
     * @return Le groupe trouvé ou null
     */
    public GitLabGroup findByGitlabGroupId(Integer gitlabGroupId) {
        return find("gitlabGroupId", gitlabGroupId).firstResult();
    }
    
    /**
     * Trouve un groupe GitLab par son nom
     * @param name Nom du groupe
     * @return Le groupe trouvé ou null
     */
    public GitLabGroup findByName(String name) {
        return find("name", name).firstResult();
    }
}
