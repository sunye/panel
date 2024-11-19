package capstone.core.user;


import capstone.core.teachingunit.TeachingUnit;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
@DiscriminatorValue("Student")
public class Student extends Users {
    @Column(unique = true)
    private String number;

    public Student(String username, String password, String number) {
        super(username, password);
        this.number = number;
    }

}
