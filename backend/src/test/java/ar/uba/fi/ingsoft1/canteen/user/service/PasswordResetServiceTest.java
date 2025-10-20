package ar.uba.fi.ingsoft1.canteen.user.service;

import ar.uba.fi.ingsoft1.canteen.user.EmailService;
import ar.uba.fi.ingsoft1.canteen.user.PasswordResetService;
import ar.uba.fi.ingsoft1.canteen.user.User;
import ar.uba.fi.ingsoft1.canteen.user.UserRepository;
import ar.uba.fi.ingsoft1.canteen.user.refresh_token.RefreshToken;
import ar.uba.fi.ingsoft1.canteen.user.refresh_token.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PasswordResetServiceTest {

    private RefreshTokenService tokenService;
    private UserRepository userRepository;
    private EmailService emailService;
    private PasswordResetService passwordResetService;

    @BeforeEach
    void setUp() {
        tokenService = mock(RefreshTokenService.class);
        userRepository = mock(UserRepository.class);
        emailService = mock(EmailService.class);
        passwordResetService = new PasswordResetService(tokenService, userRepository, emailService);
    }

    @Test
    void requestPasswordResetSendsEmailWithToken() {
        User user = new User();
        user.setMail("test@example.com");
        user.setName("testUser");

        RefreshToken token = new RefreshToken("abc123", user, null);

        when(userRepository.findByMail("test@example.com")).thenReturn(Optional.of(user));
        when(tokenService.createFor(user)).thenReturn(token);

        passwordResetService.requestPasswordReset("test@example.com");

        verify(emailService).sendMail(
                eq("test@example.com"),
                eq("Recuperación de contraseña"),
                contains("Usá este link para restablecer tu contraseña: https://tu-frontend.com/reset-password?token=abc123")
        );
    }

    @Test
    void requestPasswordResetThrowsWhenUserNotFound() {
        when(userRepository.findByMail("missing@example.com")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> passwordResetService.requestPasswordReset("missing@example.com")
        );

        assertEquals("Usuario no encontrado", ex.getMessage());
        verifyNoInteractions(emailService);
    }

    @Test
    void resetPasswordUpdatesUserPassword() {
        User user = new User();
        user.setPassword("oldPass");
        RefreshToken token = new RefreshToken("token123", user, null);

        when(tokenService.findByValue("token123")).thenReturn(Optional.of(token));

        passwordResetService.resetPassword("token123", "newSecret123");

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertTrue(new BCryptPasswordEncoder().matches("newSecret123", savedUser.getPassword()));
    }

    @Test
    void resetPasswordThrowsWhenTokenInvalid() {
        when(tokenService.findByValue("invalid")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> passwordResetService.resetPassword("invalid", "irrelevant")
        );

        assertEquals("Token inválido o expirado", ex.getMessage());
        verify(userRepository, never()).save(any());
    }
}
