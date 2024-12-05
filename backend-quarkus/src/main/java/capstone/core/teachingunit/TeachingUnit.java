package capstone.core.teachingunit;

import capstone.core.labevaluation.LabEvaluation;
import capstone.core.user.Student;
import capstone.core.user.Users;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collection;


@Entity
@Table(name = "TEACHING_UNIT")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TeachingUnit {

    @Id
    @Column(unique = true)
    private String code;

    private String name;

    @ManyToMany(mappedBy = "teachingUnits")
    private Collection<Users> users = new ArrayList<>();

    @OneToMany(mappedBy = "teachingUnit")
    private Collection<LabEvaluation> labEvaluations;

    public TeachingUnit(String code, String name) {
        this.code = code;
        this.name = name;
    }

}
