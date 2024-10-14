package capstone.core.user;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "USERS")
@NoArgsConstructor
@Getter
@Setter
public class Users {
    @Id
    @GeneratedValue
    private Long id;
    @Column(unique = true)
    private String username;
    private String password;
    @Column(unique = true)

    private String token;

    /**
     * Constructor of a User with two field.
     * userPlayer field is set to null.
     * @param username username field
     * @param password password field
     */
    public Users(String username, String password, String token){
        this.username = username;
        this.password = password;
        this.token = token;
    }
}
