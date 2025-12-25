package capstone.core.entity.labevaluation;

import capstone.core.entity.studentgroup.GroupCreationMode;
import capstone.core.entity.studentgroup.StudentGroup;
import capstone.core.entity.teachingunit.TeachingUnit;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "lab_evaluation")
public class LabEvaluation {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    /**
     * Nom/titre de l'évaluation pratique
     */
    private String name;

    @Temporal(TemporalType.DATE)
    private Date startDate;

    @Temporal(TemporalType.DATE)
    private Date endDate;

    /**
     * Mode de création des groupes: RANDOM ou MANUAL
     */
    @Enumerated(EnumType.STRING)
    private GroupCreationMode groupCreationMode;

    /**
     * Taille des groupes d'étudiants
     */
    private Integer groupSize;

    /**
     * Unité d'enseignement à laquelle appartient cette évaluation
     */
    @ManyToOne
    @JoinColumn(name = "teaching_unit_code")
    private TeachingUnit teachingUnit;

    /**
     * Projet GitLab de référence (optionnel) à utiliser comme modèle pour forker
     */
    @ManyToOne
    @JoinColumn(name = "reference_project_id")
    private GitProject referenceProject;

    /**
     * Liste des groupes d'étudiants pour cette évaluation
     */
    @OneToMany(mappedBy = "labEvaluation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StudentGroup> studentGroups = new ArrayList<>();
}
