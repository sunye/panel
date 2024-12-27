package capstone.core.entity.labevaluation;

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
public class GitProject {
    @Id
    @GeneratedValue
    private Long id;
    @Column(unique = true)
    private Integer gitProjectId;

    private String description;

    @OneToOne(mappedBy = "gitProject")
    private LabEvaluation labEvaluation;
}
