package ar.uba.fi.ingsoft1.canteen.config.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private static final String TEST_SECRET = "dGhpc2lzYXZlcnlsb25nc2VjcmV0a2V5Zm9ySldUdG9rZW5zMTIzNDU2Nzg5MA=="; // Base64
                                                                                                                  // encoded
                                                                                                                  // secret
    private static final Long TEST_EXPIRATION = 3600000L; // 1 hour

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(TEST_SECRET, TEST_EXPIRATION);
    }

    @Test
    void createToken_shouldGenerateValidToken() {
        JwtUserDetails userDetails = new JwtUserDetails("test@example.com", "STUDENT");

        String token = jwtService.createToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.split("\\.").length == 3); // JWT has 3 parts separated by dots
    }

    @Test
    void extractVerifiedUserDetails_withValidToken_shouldReturnUserDetails() {
        JwtUserDetails originalDetails = new JwtUserDetails("user@example.com", "ADMIN");
        String token = jwtService.createToken(originalDetails);

        Optional<JwtUserDetails> extractedDetails = jwtService.extractVerifiedUserDetails(token);

        assertTrue(extractedDetails.isPresent());
        assertEquals("user@example.com", extractedDetails.get().username());
        assertEquals("ADMIN", extractedDetails.get().role());
    }

    @Test
    void extractVerifiedUserDetails_withInvalidToken_shouldThrowException() {
        String invalidToken = "invalid.token.here";

        assertThrows(ResponseStatusException.class, () -> {
            jwtService.extractVerifiedUserDetails(invalidToken);
        });
    }

    @Test
    void extractVerifiedUserDetails_withMalformedToken_shouldThrowException() {
        String malformedToken = "not-a-jwt-token";

        assertThrows(ResponseStatusException.class, () -> {
            jwtService.extractVerifiedUserDetails(malformedToken);
        });
    }

    @Test
    void createToken_withDifferentRoles_shouldGenerateDistinctTokens() {
        JwtUserDetails student = new JwtUserDetails("student@example.com", "STUDENT");
        JwtUserDetails admin = new JwtUserDetails("admin@example.com", "ADMIN");

        String studentToken = jwtService.createToken(student);
        String adminToken = jwtService.createToken(admin);

        assertNotEquals(studentToken, adminToken);
    }

    @Test
    void extractVerifiedUserDetails_shouldPreserveRole() {
        JwtUserDetails details = new JwtUserDetails("staff@example.com", "STAFF_ACTIVE");
        String token = jwtService.createToken(details);

        Optional<JwtUserDetails> extracted = jwtService.extractVerifiedUserDetails(token);

        assertTrue(extracted.isPresent());
        assertEquals("STAFF_ACTIVE", extracted.get().role());
    }

    @Test
    void extractVerifiedUserDetails_shouldPreserveUsername() {
        String email = "testuser@domain.com";
        JwtUserDetails details = new JwtUserDetails(email, "STUDENT");
        String token = jwtService.createToken(details);

        Optional<JwtUserDetails> extracted = jwtService.extractVerifiedUserDetails(token);

        assertTrue(extracted.isPresent());
        assertEquals(email, extracted.get().username());
    }

    @Test
    void createToken_shouldCreateNonExpiredToken() {
        JwtUserDetails details = new JwtUserDetails("user@test.com", "STUDENT");

        String token = jwtService.createToken(details);
        Optional<JwtUserDetails> extracted = jwtService.extractVerifiedUserDetails(token);

        assertTrue(extracted.isPresent());
        assertEquals("user@test.com", extracted.get().username());
    }

    @Test
    void jwtUserDetails_shouldStoreUsernameAndRole() {
        JwtUserDetails details = new JwtUserDetails("john@example.com", "ADMIN");

        assertEquals("john@example.com", details.username());
        assertEquals("ADMIN", details.role());
    }
}
