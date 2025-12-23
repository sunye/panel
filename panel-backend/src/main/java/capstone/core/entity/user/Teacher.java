package capstone.core.entity.user;


import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
// lombok.AllArgsConstructor removed: constructor handled manually
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@Getter
@Setter
@DiscriminatorValue("Teacher")
public class Teacher extends Users {
    public String getGitlabToken() { return super.getGitlabToken(); }
    public void setGitlabToken(String token) { super.setGitlabToken(token); }
    public String getGitlabUsername() { return super.getGitlabUsername(); }
    public void setGitlabUsername(String username) { super.setGitlabUsername(username); }
    // Teacher no longer stores a separate token field; use Users.gitlabToken instead

    public Teacher(String username, String firstname, String lastname, String password, String token) {
        super(username, firstname, lastname, password);
        // store provided token in the inherited gitlabToken field
        this.setGitlabToken(token);
    }

    // Backwards-compatible accessors for legacy code/tests that used Teacher.getToken()/setToken()
    public String getToken() {
        return this.getGitlabToken();
    }

    public void setToken(String token) {
        this.setGitlabToken(token);
    }
}
