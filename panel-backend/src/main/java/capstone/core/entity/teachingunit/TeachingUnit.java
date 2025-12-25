package capstone.core.entity.teachingunit;

import capstone.core.entity.labevaluation.LabEvaluation;
import capstone.core.entity.user.Users;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;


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

    @OneToMany(mappedBy = "teachingUnit", fetch = FetchType.EAGER)
    private Collection<LabEvaluation> labEvaluations = new ArrayList<>();

    public TeachingUnit(String code, String name) {
        this.code = code;
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TeachingUnit other = (TeachingUnit) o;
        return Objects.equals(code, other.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

}
