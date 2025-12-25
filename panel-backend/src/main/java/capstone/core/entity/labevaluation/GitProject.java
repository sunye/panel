package capstone.core.entity.labevaluation;

import capstone.core.entity.gitlab.GitLabGroup;
import capstone.core.entity.studentgroup.StudentGroup;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "git_project")
public class GitProject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * ID du projet dans GitLab (fourni par l'API GitLab)
     */
    private Integer gitProjectId;

    /**
     * Description du projet
     */
    private String description;

    /**
     * URL du dépôt Git
     */
    private String repositoryUrl;

    /**
     * Statut du pipeline CI/CD (ex: "success", "failed", "running", "pending")
     */
    private String pipelineStatus;

    /**
     * Indique si le projet est un fork d'un projet de référence
     */
    private Boolean isFork = false;

    /**
     * ID du projet source si c'est un fork
     */
    private Integer forkedFromProjectId;

    /**
     * Groupe GitLab auquel appartient ce projet
     */
    @ManyToOne
    @JoinColumn(name = "gitlab_group_id")
    private GitLabGroup gitLabGroup;

    /**
     * Groupe d'étudiants associé à ce projet
     */
    @OneToOne
    @JoinColumn(name = "student_group_id")
    private StudentGroup studentGroup;
}
