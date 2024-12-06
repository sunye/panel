package capstone.controller.credentials;


import capstone.core.user.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collection;
import java.util.List;

@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
public class UserCredentials {
    private String username;
    private String password;
    private String token;
    private String number;
    private List<UserRole> roles;

    public UserCredentials(String username) {
        this.username = username;
    }
}
