package capstone.controller.credentials;


import capstone.core.entity.user.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
public class UserCredentials {
    private String username;
    private String firstname;
    private String lastname;
    private String password;
    private String token;
    private String number;
    private List<UserRole> roles;

    public UserCredentials(String username, String number) {
        this.username = username;
        this.number = number;
    }

    public UserCredentials(String username, List<UserRole> roles) {
        this.username = username;
        this.number = "";
        this.firstname = "";
        this.lastname = "";
        this.token = "";
        this.password = "";
        this.roles = roles;
    }

    public UserCredentials(String username) {
        this.username = username;
    }
}
