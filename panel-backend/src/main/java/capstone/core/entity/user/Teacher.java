package capstone.core.entity.user;


import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
@DiscriminatorValue("Teacher")
public class Teacher extends Users {
    @Column(unique = true)
    private String token;

    public Teacher(String username, String firstname, String lastname, String password, String token) {
        super(username,firstname,lastname,password);
        this.token = token;
    }
}
