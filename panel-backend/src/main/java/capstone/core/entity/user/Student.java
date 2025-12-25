package capstone.core.entity.user;


import jakarta.persistence.*;
// Lombok supprimé, getters/setters ajoutés manuellement

@Entity
// Lombok supprimé
@DiscriminatorValue("Student")
public class Student extends Users {
    public Student() { super(); }
    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }
    @Column(unique = true)
    private String number;

    // Constructeurs et getters déjà présents plus haut, doublons supprimés

    public Student(String username,String firstname, String lastname, String password, String number) {
        super(username, firstname, lastname,password);
        this.number = number;
    }

    // Ajout des getters pour compatibilité avec ProjectEvaluationServiceImpl
    public String getEmail() {
        return getUsername() + "@etu.univ.fr";
    }

    public String getFirstName() {
        return getFirstname();
    }

    public String getLastName() {
        return getLastname();
    }

}
