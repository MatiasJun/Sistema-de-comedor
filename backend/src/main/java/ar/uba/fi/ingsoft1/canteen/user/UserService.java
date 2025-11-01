package ar.uba.fi.ingsoft1.canteen.user;

import ar.uba.fi.ingsoft1.canteen.config.security.JwtService;
import ar.uba.fi.ingsoft1.canteen.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.canteen.user.refresh_token.RefreshToken;
import ar.uba.fi.ingsoft1.canteen.user.refresh_token.RefreshTokenService;
import ar.uba.fi.ingsoft1.canteen.user.verification_token.VerificationToken;
import ar.uba.fi.ingsoft1.canteen.user.verification_token.VerificationTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
class UserService implements UserDetailsService {

    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;
    private final EmailService emailService;
    private final VerificationTokenService verificationTokenService;
    private final PasswordResetService passwordResetService;

    @Autowired
    UserService(
            JwtService jwtService,
            PasswordEncoder passwordEncoder,
            UserRepository userRepository,
            RefreshTokenService refreshTokenService, EmailService emailService, VerificationTokenService verificationTokenService, PasswordResetService passwordResetService
    ) {
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.refreshTokenService = refreshTokenService;
        this.emailService = emailService;
        this.verificationTokenService = verificationTokenService;
        this.passwordResetService = passwordResetService;
    }

    @Override
    public UserDetails loadUserByUsername(String mail) throws UsernameNotFoundException {
        return userRepository
                .findByMail(mail)
                .orElseThrow(() -> {
                    var msg = String.format("Email '%s' no encontrado", mail);
                    return new UsernameNotFoundException(msg);
                });
    }

    public Optional<TokenDTO> createUser(UserCreateDTO data) {
        if (userRepository.findByMail(data.mail()).isPresent()) {
            throw new IllegalArgumentException("Este mail ya está en uso.");
        }

        var user = data.asUser(passwordEncoder::encode);
        user.setVerified(false);

        // 🆕 Asignar avatar predeterminado si el usuario no cargó uno
        if (user.getAvatarUrl() == null || user.getAvatarUrl().isEmpty()) {
            user.setAvatarUrl(User.DEFAULT_AVATAR_URL);
        }

        userRepository.save(user);

        var token = verificationTokenService.createFor(user);
        String verificationLink = "http://localhost:8080/users/verify?token=" + token.getValue();

        emailService.sendMail(
                user.getMail(),
                "Verificación de cuenta - Comedor Universitario",
                """
                ¡Hola %s!
                
                Bienvenido al sistema del comedor universitario.
                Por favor verificá tu cuenta haciendo clic en el siguiente enlace:
                
                %s
                
                Este enlace expirará en 24 horas.
                """.formatted(user.getUsername(), verificationLink)
        );

        return Optional.of(new TokenDTO(null, token.getValue()));
    }



//    public Optional<UserLoginResponseDTO> loginUser(UserLoginDTO data) {
//        return userRepository.findByMail(data.mail())
//                .filter(user -> passwordEncoder.matches(data.password(), user.getPassword()))
//                .map(user -> {
//                    if (!user.isVerified()) {
//                        throw new UnverifiedUserException("El usuario aún no verificó su cuenta.");
//                    }
//                    TokenDTO tokens = generateTokens(user);
//                    return new UserLoginResponseDTO(
//                            user.getName(),
//                            user.getSurname(),
//                            user.getRole(),
//                            tokens.accessToken(),
//                            tokens.refreshToken()
//                    );
//                });
//    }

    public Optional<UserLoginResponseDTO> loginUser(UserLoginDTO data) {
        User user = userRepository.findByMail(data.mail())
                .orElseThrow(() -> new InvalidCredentialsException("Credenciales inválidas - mail o contraseña no coiciden."));

        if (!passwordEncoder.matches(data.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Credenciales inválidas - mail o contraseña no coiciden");
        }

        if (!user.isVerified()) {
            throw new UnverifiedUserException("El usuario aún no verificó su cuenta.");
        }

        if (user.isStaffWithoutAccess()) {
            throw new InactiveStaffUserException("El usuario de personal no tiene acceso. Contacte al administrador.");
        }

        TokenDTO tokens = generateTokens(user);
        return Optional.of(new UserLoginResponseDTO(
                user.getName(),
                user.getSurname(),
                user.getRole(),
                tokens.accessToken(),
                tokens.refreshToken()
        ));
    }



    public Optional<User> updateUserAccessById(Long id, boolean hasAccess) {
        return userRepository.findById(id).map(user -> {
            if (hasAccess) {
                user.setRole(Role.STAFF_ACTIVE);
            } else {
                user.setRole(Role.STAFF_INACTIVE);
            }
            userRepository.save(user);
            return user;
        });
    }


    public boolean verifyUser(String tokenValue) {
        return verificationTokenService.findByValue(tokenValue)
                .filter(VerificationToken::isValid)
                .map(token -> {
                    User user = token.getUser();
                    user.setVerified(true);
                    userRepository.save(user);
                    return true;
                })
                .orElse(false);
    }

    public boolean resendVerificationMail(String mail) {
        Optional<User> maybeUser = userRepository.findByMail(mail);

        if (maybeUser.isEmpty()) return false;

        User user = maybeUser.get();

        if (user.isVerified()) return false;

        RefreshToken verificationToken = refreshTokenService.createFor(user);

        String link = "https://localhost:8080/users/verify?token=" + verificationToken.getValue();

        emailService.sendMail(
                user.getMail(),
                "Verificación de cuenta",
                "Hola " + user.getName() + ",\n\n" +
                        "Por favor verificá tu cuenta haciendo clic en el siguiente enlace:\n" +
                        link + "\n\n" +
                        "Si no solicitaste esta cuenta, ignorá este correo."
        );

        return true;
    }

    public void requestPasswordReset(String email) {
        passwordResetService.requestPasswordReset(email);
    }

    public void resetPassword(String token, String newPassword) {
        passwordResetService.resetPassword(token, newPassword);
    }


    Optional<TokenDTO> refresh(RefreshDTO data) {
        return refreshTokenService.findByValue(data.refreshToken())
                .map(RefreshToken::user)
                .map(this::generateTokens);
    }

    private TokenDTO generateTokens(User user) {
        String accessToken = jwtService.createToken(new JwtUserDetails(
                user.getUsername(),
                user.getRole().name()
        ));
        RefreshToken refreshToken = refreshTokenService.createFor(user);
        return new TokenDTO(accessToken, refreshToken.value());
    }


    public void userLogout(String refreshToken){
        refreshTokenService.deleteByValue(refreshToken);
    }

    public List<StaffUserDTO> getAllStaffUsers() {
        List<User> staffUsers = userRepository.findByRoleIn(List.of(Role.STAFF_INACTIVE, Role.STAFF_ACTIVE));
        return staffUsers.stream()
                .map(user -> new StaffUserDTO(
                        user.getId(),
                        user.getName(),
                        user.getSurname(),
                        user.getMail(),
                        user.getRole() == Role.STAFF_ACTIVE
                ))
                .toList();
    }


}
