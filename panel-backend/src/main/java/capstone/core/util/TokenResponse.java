package capstone.core.util;

import capstone.core.entity.user.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@Getter
@Setter
public class TokenResponse {

    private String jwtToken;
    private String expiresIn;
    private List<UserRole> roles;
    private String username;
    private String gitlabToken;
}

