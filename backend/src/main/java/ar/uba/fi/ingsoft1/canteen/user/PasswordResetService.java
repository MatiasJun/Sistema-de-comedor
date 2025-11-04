package ar.uba.fi.ingsoft1.canteen.user;


import ar.uba.fi.ingsoft1.canteen.user.refresh_token.RefreshToken;
import ar.uba.fi.ingsoft1.canteen.user.refresh_token.RefreshTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetService {

    private final RefreshTokenService tokenService;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Value("${app.frontend-url}")
    private String FRONTEND_EXTERNAL_URL;

    @Autowired
    public PasswordResetService(RefreshTokenService tokenService, UserRepository userRepository, EmailService emailService) {
        this.tokenService = tokenService;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    public void requestPasswordReset(String email) {
        User user = userRepository.findByMail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        RefreshToken token = tokenService.createFor(user);

        emailService.sendMail(
                user.getUsername(),
                "Recuperación de contraseña",
                "Usá este link para restablecer tu contraseña: " +
                        FRONTEND_EXTERNAL_URL + "/reset-password?token=" + token.getValue()
        );
    }

    public void resetPassword(String tokenValue, String newPassword) {
        RefreshToken token = tokenService.findByValue(tokenValue)
                .orElseThrow(() -> new RuntimeException("Token inválido o expirado"));

        User user = token.getUser();
        user.setPassword(encryptPassword(newPassword));
        userRepository.save(user);
    }

    private String encryptPassword(String password) {
        return new BCryptPasswordEncoder().encode(password);
    }
}

