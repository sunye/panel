package capstone.core.entity.user;

import capstone.core.entity.teachingunit.TeachingUnit;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String username;
    private String firstname;
    private String lastname;
    private String password;

    @ManyToMany(cascade = CascadeType.MERGE, fetch = FetchType.EAGER)
    @JoinTable(
            name = "users_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private List<UserRole> roles = new ArrayList<>();
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(
            name = "user_teaching_units",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "teaching_unit_code")
    )
    private Collection<TeachingUnit> teachingUnits = new ArrayList<>();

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

    public Users(String username, String firstname, String lastname, String password){
        this.username = username;
        this.firstname = firstname;
        this.lastname = lastname;
        this.password = password;
    }

    public String[] returnRoles(){
        String[] roles = new String[this.roles.size()];
        for(int i = 0; i < this.roles.size(); i++){
            roles[i] = this.roles.get(i).getRole();
        }
        return roles;
    }
}
