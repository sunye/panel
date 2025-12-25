package capstone.data.repository;


import capstone.core.entity.user.Student;
import capstone.core.entity.user.Teacher;
import capstone.core.entity.user.Users;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@QuarkusTest
@Transactional
class UsersRepositoryTest {
    @Inject
    private UsersRepository userRepository;

    private Users user;
    @BeforeEach
    void setUp() {
        user = new Teacher("username","firstname", "lastname","password","token");
    }

    @Test
    @DisplayName("test add, change password and check")
    void testInsertTeacher() {
        //CONFIG
        //ACTION
        userRepository.persist(user);

        userRepository.findByUser(user).setPassword("pass");

        //VERIFY
        Assertions.assertTrue(userRepository.findById(user.getId()) != null);
        Assertions.assertEquals(user, userRepository.findByUser(user));

        Assertions.assertEquals("pass", userRepository.findByUser(user).getPassword());
        Assertions.assertNotEquals("password", userRepository.findByUser(user).getPassword());

        Assertions.assertEquals(user, userRepository.findByUsername("username"));
    }

    @Test
    @DisplayName("test add, change password and check")
    void testInsertStudent() {
        //CONFIG
        //ACTION
        user = new Student("username-2","student-firstname","student-lastname","pass","");
        userRepository.persist(user);

        userRepository.findByUser(user).setPassword("pass");

        //VERIFY
        Assertions.assertTrue(userRepository.findById(user.getId()) != null);
        Assertions.assertEquals(user, userRepository.findByUser(user));

        Assertions.assertEquals("pass", userRepository.findByUser(user).getPassword());
        Assertions.assertNotEquals("password", userRepository.findByUser(user).getPassword());

        Assertions.assertEquals(user, userRepository.findByUsername("username-2"));
    }
}
