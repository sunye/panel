package capstone.data.repository;


import capstone.core.user.Users;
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
        user = new Users("username", "password","token");
    }

    @Test
    @DisplayName("test add, change password and check")
    void testInsertUser() {
        //CONFIG
        //ACTION
        userRepository.save(user);
        userRepository.findByUser(user).setPassword("pass");

        //VERIFY
        Assertions.assertTrue(userRepository.existsById(user.getId()));
        Assertions.assertEquals(user, userRepository.findByUser(user));
        Assertions.assertEquals(1, userRepository.findAll().size());
        Assertions.assertEquals(1,userRepository.count());

        Assertions.assertEquals("pass", userRepository.findByUser(user).getPassword());
        Assertions.assertNotEquals("password", userRepository.findByUser(user).getPassword());

        Assertions.assertEquals(user, userRepository.findByUserName("username"));
    }
}
