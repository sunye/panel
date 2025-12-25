package capstone.core.entity.studentgroup;

import capstone.core.entity.labevaluation.GitProject;
import capstone.core.entity.labevaluation.LabEvaluation;
import capstone.core.entity.user.Student;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente un groupe d'étudiants pour une évaluation pratique.
 * Chaque groupe est associé à un projet GitLab.
 */
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "student_group")
public class StudentGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nom du groupe (ex: "Groupe 1", "Groupe A")
     */
    private String name;

    /**
     * Taille du groupe (nombre d'étudiants)
     */
    private Integer groupSize;

    /**
     * Mode de création du groupe: "RANDOM" (aléatoire) ou "MANUAL" (manuel)
     */
    @Enumerated(EnumType.STRING)
    private GroupCreationMode creationMode;

    /**
     * L'évaluation pratique à laquelle appartient ce groupe
     */
    @ManyToOne
    @JoinColumn(name = "lab_evaluation_id")
    private LabEvaluation labEvaluation;

    /**
     * Liste des étudiants membres de ce groupe
     */
    @ManyToMany(cascade = CascadeType.MERGE, fetch = FetchType.LAZY)
    @JoinTable(
            name = "student_group_members",
            joinColumns = @JoinColumn(name = "group_id"),
            inverseJoinColumns = @JoinColumn(name = "student_id")
    )
    private List<Student> students = new ArrayList<>();

    /**
     * Projet GitLab associé à ce groupe
     */
    @OneToOne(mappedBy = "studentGroup", cascade = CascadeType.ALL)
    private GitProject gitProject;

    public StudentGroup(String name, Integer groupSize, GroupCreationMode creationMode) {
        this.name = name;
        this.groupSize = groupSize;
        this.creationMode = creationMode;
    }
}
