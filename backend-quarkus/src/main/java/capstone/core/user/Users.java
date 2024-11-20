package capstone.core.user;

import capstone.core.teachingunit.TeachingUnit;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collection;

@Entity
@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Users {
    @Id
    @GeneratedValue
    private Long id;
    @Column(unique = true)
    private String username;
    private String password;

    @ManyToMany
    @JoinTable(
            name = "user_teaching_units",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "teaching_unit_code")
    )
    private Collection<TeachingUnit> teachingUnits;

    /**
     * Constructor of a User with two field.
     * userPlayer field is set to null.
     * @param username username field
     * @param password password field
     */
    public Users(String username, String password){
        this.username = username;
        this.password = password;
    }
}
