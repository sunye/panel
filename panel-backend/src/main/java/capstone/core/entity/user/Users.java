package capstone.core.entity.user;

import capstone.core.entity.teachingunit.TeachingUnit;
import jakarta.persistence.*;
// Lombok supprimé, getters/setters ajoutés manuellement

import java.util.ArrayList;
import java.util.List;
import java.util.Collection;

@Entity
// Lombok supprimé
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Users {
    public Users() {}
    public void setUsername(String username) { this.username = username; }
    public void setFirstname(String firstname) { this.firstname = firstname; }
    public void setLastname(String lastname) { this.lastname = lastname; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getGitlabToken() { return gitlabToken; }
    public void setGitlabToken(String gitlabToken) { this.gitlabToken = gitlabToken; }
    public String getGitlabUsername() { return gitlabUsername; }
    public void setGitlabUsername(String gitlabUsername) { this.gitlabUsername = gitlabUsername; }
    public List<UserRole> getRoles() { return roles; }
    public void setRoles(List<UserRole> roles) { this.roles = roles; }
    public Collection<TeachingUnit> getTeachingUnits() { return teachingUnits; }
    public void setTeachingUnits(Collection<TeachingUnit> teachingUnits) { this.teachingUnits = teachingUnits; }
    // Constructeurs déjà présents plus haut, doublons supprimés

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    // Getters/setters déjà présents plus haut, doublons supprimés
    public String getUsername() {
        return username;
    }

    public String getFirstname() {
        return firstname;
    }

    public String getLastname() {
        return lastname;
    }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String username;
    private String firstname;
    private String lastname;
    private String password;
    
    // GitLab configuration for this user
    @Column(name = "gitlab_token", length = 500)
    private String gitlabToken;
    
    @Column(name = "gitlab_username")
    private String gitlabUsername;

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
