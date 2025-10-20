package ar.uba.fi.ingsoft1.canteen.user;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {
    User user = new User(
            "juan@test.com",
            "Juan",
            "Pérez",
            "password123",
            "Chorroarin 1009",
            25,
            Gender.MALE,
            Role.ADMIN
    );

    @Test
    void testUserCreationAndAuthorities() {
        assertEquals("juan@test.com", user.getUsername());
        assertEquals("password123", user.getPassword());
        assertFalse(user.isVerified());
        assertEquals(Role.ADMIN, user.getRole());
        assertEquals(List.of(new SimpleGrantedAuthority("ADMIN")), user.getAuthorities());
    }

    @Test
    void testSetVerified() {
        user.setVerified(true);
        assertTrue(user.isVerified());
    }

    @Test
    void testSetPassword() {
        user.setPassword("secret");
        assertEquals("secret", user.getPassword());
    }
}
