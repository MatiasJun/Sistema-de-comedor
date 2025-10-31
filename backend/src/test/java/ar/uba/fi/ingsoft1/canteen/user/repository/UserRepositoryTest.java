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

import java.util.List;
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

    @Test
    void testFindByRoleIn() {
        // Clear the repository first to ensure a clean state
        userRepository.deleteAll();

        // Create and save users with different roles
        User student = new User("student@test.com", "Student", "Test", "pass", "Calle 1", 20, Gender.MALE, Role.STUDENT);
        User admin = new User("admin@test.com", "Admin", "Test", "pass", "Calle 2", 30, Gender.FEMALE, Role.ADMIN);
        User staffActive = new User("staff@test.com", "Staff", "Test", "pass", "Calle 3", 25, Gender.MALE, Role.STAFF_ACTIVE);
        
        userRepository.save(student);
        userRepository.save(admin);
        userRepository.save(staffActive);

        // Test finding admin and staff users
        List<User> staffAndAdmin = userRepository.findByRoleIn(List.of(Role.ADMIN, Role.STAFF_ACTIVE));
        assertEquals(2, staffAndAdmin.size());
        assertEquals(0, staffAndAdmin.stream().filter(user -> user.getRole() == Role.STUDENT).count());
        assertEquals(1, staffAndAdmin.stream().filter(user -> user.getRole() == Role.ADMIN).count());
        assertEquals(1, staffAndAdmin.stream().filter(user -> user.getRole() == Role.STAFF_ACTIVE).count());

        // Test finding only STUDENT users
        List<User> students = userRepository.findByRoleIn(List.of(Role.STUDENT));
        assertEquals(1, students.size());
        assertEquals(Role.STUDENT, students.get(0).getRole());
    }
}