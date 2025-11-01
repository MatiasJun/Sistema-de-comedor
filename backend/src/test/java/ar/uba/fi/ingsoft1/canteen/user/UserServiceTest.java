package ar.uba.fi.ingsoft1.canteen.user;

import ar.uba.fi.ingsoft1.canteen.config.security.JwtService;
import ar.uba.fi.ingsoft1.canteen.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.canteen.user.refresh_token.RefreshToken;
import ar.uba.fi.ingsoft1.canteen.user.refresh_token.RefreshTokenService;
import ar.uba.fi.ingsoft1.canteen.user.verification_token.VerificationToken;
import ar.uba.fi.ingsoft1.canteen.user.verification_token.VerificationTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private JwtService jwtService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RefreshTokenService refreshTokenService;
    @Mock
    private EmailService emailService;
    @Mock
    private VerificationTokenService verificationTokenService;
    @Mock
    private PasswordResetService passwordResetService;

    @Value("${jwt.refresh.expiration}") Long expiration;

    @InjectMocks
    private UserService userService;

    User createUser(){
        return new User(
                "juan@test.com",
                "Juan",
                "Pérez",
                "password123",
                "Chorroarin 1009",
                25,
                Gender.MALE,
                Role.STUDENT
        );
    }

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void loadUserByUsernameFound() {
        User user = new User();
        user.setMail("test@example.com");
        when(userRepository.findByMail("test@example.com")).thenReturn(Optional.of(user));

        var result = userService.loadUserByUsername("test@example.com");
        assertEquals(user, result);
    }

    @Test
    void loadUserByUsernameNotFound() {
        when(userRepository.findByMail("missing@example.com")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> userService.loadUserByUsername("missing@example.com"));
    }

    @Test
    void createUserOk() {
        UserCreateDTO dto = mock(UserCreateDTO.class);
        User user = new User();
        user.setMail("test@example.com");

        when(dto.mail()).thenReturn("test@example.com");
        when(userRepository.findByMail("test@example.com")).thenReturn(Optional.empty());
        when(dto.asUser(any())).thenReturn(user);

        VerificationToken token = new VerificationToken();
        token.setValue("token123");
        token.setUser(user);
        when(verificationTokenService.createFor(user)).thenReturn(token);

        var result = userService.createUser(dto);

        assertTrue(result.isPresent());
        assertEquals("token123", result.get().refreshToken());
        verify(userRepository).save(user);
        verify(emailService).sendMail(eq("test@example.com"), any(), contains("token123"));
    }

    @Test
    void createUserAlreadyExists() {
        UserCreateDTO dto = mock(UserCreateDTO.class);
        when(dto.mail()).thenReturn("existing@example.com");
        when(userRepository.findByMail("existing@example.com")).thenReturn(Optional.of(new User()));

        assertThrows(IllegalArgumentException.class, () -> userService.createUser(dto));
    }

    @Test
    void loginUserOk() {
        User user = new User();
        user.setVerified(true);
        user.setPassword("encoded123");
        user.setRole(Role.STUDENT);
        user.setName("agus");

        when(userRepository.findByMail("mail@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("1234", "encoded123")).thenReturn(true);
        when(jwtService.createToken(any(JwtUserDetails.class))).thenReturn("access");
        RefreshToken ref = new RefreshToken("refresh", user, Instant.MAX);
        when(refreshTokenService.createFor(user)).thenReturn(ref);

        UserLoginDTO dto = new UserLoginDTO("mail@example.com", "1234");

        var result = userService.loginUser(dto);
        assertTrue(result.isPresent());
        assertEquals("refresh", result.get().refreshToken());
    }

    @Test
    void loginUserWrongPassword() {
        User user = new User();
        user.setPassword("encoded123");
        user.setVerified(true);

        when(userRepository.findByMail("mail@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded123")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () ->
                userService.loginUser(new UserLoginDTO("mail@example.com", "wrong"))
        );
    }

    @Test
    void loginUserUnverified() {
        User user = new User();
        user.setPassword("encoded123");
        user.setVerified(false);
        when(userRepository.findByMail("mail@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        assertThrows(UnverifiedUserException.class,
                () -> userService.loginUser(new UserLoginDTO("mail@example.com", "1234")));
    }

    @Test
    void loginUserInactiveStaffShouldThrow() {
        User user = new User();
        user.setVerified(true);
        user.setPassword("encoded123");
        user.setRole(Role.STAFF_INACTIVE);

        when(userRepository.findByMail("staff@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("pass123", "encoded123")).thenReturn(true);

        assertThrows(InactiveStaffUserException.class,
                () -> userService.loginUser(new UserLoginDTO("staff@example.com", "pass123")));
    }

    @Test
    void updateUserAccessByIdOk() {
        User user = new User();
        user.setRole(Role.STAFF_INACTIVE);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        var result = userService.updateUserAccessById(1L, true);
        assertTrue(result.isPresent());
        assertEquals(Role.STAFF_ACTIVE, result.get().getRole());
        verify(userRepository).save(user);
    }

    @Test
    void updateUserAccessByIdNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        var result = userService.updateUserAccessById(1L, true);
        assertTrue(result.isEmpty());
    }

    @Test
    void verifyUserValidWithRealToken() {
        User user = new User();
        VerificationToken token = new VerificationToken("token123", user, Instant.now().plusSeconds(3600));

        when(verificationTokenService.findByValue("token123")).thenReturn(Optional.of(token));

        boolean result = userService.verifyUser("token123");

        assertTrue(result);
        verify(userRepository).save(user);
    }

    @Test
    void verifyUserInvalid() {
        when(verificationTokenService.findByValue("invalid")).thenReturn(Optional.empty());
        boolean result = userService.verifyUser("invalid");
        assertFalse(result);
    }

    @Test
    void resendVerificationMailOk() {
        User user = new User();
        user.setMail("test@example.com");
        user.setName("Agustin");
        user.setVerified(false);
        when(userRepository.findByMail("test@example.com")).thenReturn(Optional.of(user));

        RefreshToken token = new RefreshToken("ref123", user, Instant.MAX);
        when(refreshTokenService.createFor(user)).thenReturn(token);

        boolean result = userService.resendVerificationMail("test@example.com");
        assertTrue(result);
        verify(emailService).sendMail(eq("test@example.com"), anyString(), contains("ref123"));
    }

    @Test
    void resendVerificationMailAlreadyVerified() {
        User user = new User();
        user.setVerified(true);
        when(userRepository.findByMail("test@example.com")).thenReturn(Optional.of(user));
        boolean result = userService.resendVerificationMail("test@example.com");
        assertFalse(result);
    }

    @Test
    void resendVerificationMailNotFound() {
        when(userRepository.findByMail("missing@example.com")).thenReturn(Optional.empty());
        boolean result = userService.resendVerificationMail("missing@example.com");
        assertFalse(result);
    }

    @Test
    void requestPasswordResetDelegates() {
        userService.requestPasswordReset("test@example.com");
        verify(passwordResetService).requestPasswordReset("test@example.com");
    }

    @Test
    void resetPasswordDelegates() {
        userService.resetPassword("tok123", "newPass");
        verify(passwordResetService).resetPassword("tok123", "newPass");
    }

    @Test
    void refreshOk() {
        User user = createUser();
        when(refreshTokenService.findByValue("refresh123")).thenReturn(Optional.of(new RefreshToken("refresh123", user, Instant.MAX)));
        when(jwtService.createToken(any())).thenReturn("access");
        when(refreshTokenService.createFor(user)).thenReturn(new RefreshToken("ref2", user, Instant.MAX));

        RefreshDTO dto = new RefreshDTO("refresh123");
        var result = userService.refresh(dto);
        assertTrue(result.isPresent());
        assertEquals("ref2", result.get().refreshToken());
    }

    @Test
    void userLogoutDelegates() {
        userService.userLogout("ref123");
        verify(refreshTokenService).deleteByValue("ref123");
    }

    @Test
    void getAllStaffUsers_ShouldReturnMappedDTOs() {
        // Create test users with different roles
        User activeStaff = new User(
            "active@staff.com", 
            "Active", 
            "Staff", 
            "password123",
            "Test Address 123",
            30,
            Gender.MALE,
            Role.STAFF_ACTIVE
        );

        User inactiveStaff = new User(
            "inactive@staff.com",
            "Inactive",
            "Staff",
            "password123",
            "Test Address 456",
            25,
            Gender.FEMALE,
            Role.STAFF_INACTIVE
        );

        // Mock repository to return our test users
        when(userRepository.findByRoleIn(List.of(Role.STAFF_INACTIVE, Role.STAFF_ACTIVE)))
                .thenReturn(List.of(activeStaff, inactiveStaff));

        // Call the method under test
        List<StaffUserDTO> result = userService.getAllStaffUsers();

        // Verify results
        assertEquals(2, result.size());

        // Verify active staff user mapping
        StaffUserDTO activeDTO = result.stream()
                .filter(dto -> dto.name().equals("Active"))
                .findFirst()
                .orElseThrow();
        assertEquals("Active", activeDTO.name());
        assertEquals("Staff", activeDTO.surname());
        assertEquals("active@staff.com", activeDTO.email());
        assertTrue(activeDTO.hasAccess());

        // Verify inactive staff user mapping
        StaffUserDTO inactiveDTO = result.stream()
                .filter(dto -> dto.name().equals("Inactive"))
                .findFirst()
                .orElseThrow();
        assertEquals("Inactive", inactiveDTO.name());
        assertEquals("Staff", inactiveDTO.surname());
        assertEquals("inactive@staff.com", inactiveDTO.email());
        assertFalse(inactiveDTO.hasAccess());

        // Verify repository was called with correct roles
        verify(userRepository).findByRoleIn(List.of(Role.STAFF_INACTIVE, Role.STAFF_ACTIVE));
    }
}
