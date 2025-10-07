package ar.uba.fi.ingsoft1.canteen.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class UserRepositoryTest {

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
}