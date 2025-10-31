package ar.uba.fi.ingsoft1.canteen.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/password")
@Tag(name = "3 - Password Recovery")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    @Autowired
    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    // 📨 Paso 1: enviar mail con link de recuperación
    @PostMapping("/request")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Enviar mail de recuperación de contraseña")
    public String requestPasswordReset(@RequestParam @NotBlank String email) {
        passwordResetService.requestPasswordReset(email);
        return "Correo de recuperación enviado si el usuario existe.";
    }

    // 🔑 Paso 2: restablecer la contraseña usando el token
    @PostMapping("/reset")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Restablecer contraseña con token")
    public String resetPassword(@RequestParam @NotBlank String token,
                                @RequestParam @NotBlank String newPassword) {
        passwordResetService.resetPassword(token, newPassword);
        return "Contraseña actualizada correctamente.";
    }
}
