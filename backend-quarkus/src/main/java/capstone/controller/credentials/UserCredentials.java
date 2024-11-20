package capstone.controller.credentials;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
public class UserCredentials {
    private String username;
    private String password;
    private String token;
    private String number;

    public UserCredentials(String username) {
        this.username = username;
    }
}
