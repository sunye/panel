package capstone.core.entity.gitlab;

import capstone.core.entity.labevaluation.GitProject;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente un groupe GitLab qui regroupe plusieurs projets GitLab.
 * Un groupe GitLab correspond généralement à une unité d'enseignement ou évaluation.
 */
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "gitlab_group")
public class GitLabGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * ID du groupe dans GitLab (fourni par l'API GitLab)
     */
    private Integer gitlabGroupId;

    /**
     * Nom du groupe GitLab
     */
    private String name;

    /**
     * URL du groupe GitLab
     */
    private String url;

    /**
     * Chemin complet du groupe dans GitLab (namespace)
     */
    private String fullPath;

    /**
     * Liste des projets GitLab contenus dans ce groupe
     */
    @OneToMany(mappedBy = "gitLabGroup", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GitProject> projects = new ArrayList<>();

    public GitLabGroup(String name, String url) {
        this.name = name;
        this.url = url;
    }

    public GitLabGroup(Integer gitlabGroupId, String name, String url, String fullPath) {
        this.gitlabGroupId = gitlabGroupId;
        this.name = name;
        this.url = url;
        this.fullPath = fullPath;
    }
}
