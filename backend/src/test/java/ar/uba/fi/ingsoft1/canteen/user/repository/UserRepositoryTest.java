package ar.uba.fi.ingsoft1.canteen.user.repository;

import ar.uba.fi.ingsoft1.canteen.user.Gender;
import ar.uba.fi.ingsoft1.canteen.user.Role;
import ar.uba.fi.ingsoft1.canteen.user.User;
import ar.uba.fi.ingsoft1.canteen.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class UserRepositoryTest {

    @MockitoBean
    private JavaMailSender javaMailSender;

    @Autowired
    private UserRepository userRepository;

    @Test
    void testConnectionAndInsert() {
        long countBefore = userRepository.count();

        User user = new User(
                "test@example.com",
                "Test",
                "User",
                "password123",
                "Calle 1",
                (byte) 25,
                Gender.MALE,
                Role.STUDENT
        );

        userRepository.save(user);

        long countAfter = userRepository.count();

        assertThat(countAfter).isEqualTo(countBefore + 1);
    }

    @Test
    void testFindByMail() {
        User user = new User("mail@test.com", "Juan", "Perez", "pass", "Calle 123", 25, Gender.MALE, Role.STUDENT);
        userRepository.save(user);

        var found = userRepository.findByMail("mail@test.com");
        assertTrue(found.isPresent());
        assertEquals("Juan", found.get().getName());
    }
}