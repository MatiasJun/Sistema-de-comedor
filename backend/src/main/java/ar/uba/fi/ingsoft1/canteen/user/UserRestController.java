package ar.uba.fi.ingsoft1.canteen.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
@Tag(name = "1 - Users")
class UserRestController {
    private final UserService userService;

    @Autowired
    UserRestController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping(produces = "application/json")
    @Operation(summary = "Create a new user")
    @ResponseStatus(HttpStatus.CREATED)
    @ApiResponse(responseCode = "409", description = "User already exists", content = @Content)
    ResponseEntity<TokenDTO> signUp(
            @Valid @NonNull @RequestBody UserCreateDTO data
    ) throws MethodArgumentNotValidException {
        return userService.createUser(data)
                .map(tk -> ResponseEntity.status(HttpStatus.CREATED).body(tk))
                .orElse(ResponseEntity.status(HttpStatus.CONFLICT).build());
    }


    @PostMapping(value = "/login", produces = "application/json")
    @Operation(summary = "User login")
    @ResponseStatus(HttpStatus.OK)
    @ApiResponse(responseCode = "401", description = "Invalid credentials", content = @Content)
    public ResponseEntity<UserLoginResponseDTO> login(@Valid @NonNull @RequestBody UserLoginDTO data) {
            return userService.loginUser(data)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());

    }

    @PostMapping("/logout")
    @Operation(summary = "User logout")
    public ResponseEntity<Void> logout(@RequestBody TokenDTO tokenDTO) {

        if(tokenDTO.refreshToken() != null) {
            userService.userLogout(tokenDTO.getRefreshToken());
            return ResponseEntity.ok().build();
        }
        else  {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }


    // system access for canteen personal endpoint. Only use by manager
    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping(value = "/{id}/system-access", produces = "application/json")
    @Operation(summary = "Update user access -- manager")
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @ApiResponse(responseCode = "200", description = "Access updated")
    public ResponseEntity<User> updateAccessById(
            @PathVariable Long id,
            @Valid @RequestBody UserAccessUpdateDTO accessDTO
    ) {
        return userService.updateUserAccessById(id, accessDTO.hasAccess())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }


    @PostMapping("/forward-verification")
    @Operation(summary = "Reenviar mail de verificación")
    public ResponseEntity<String> sendVerificationMail(@RequestParam String mail) {
        return userService.resendVerificationMail(mail)
                ? ResponseEntity.ok("Correo de verificación reenviado.")
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no encontrado o ya verificado.");
    }


    @GetMapping("/verify")
    @Operation(summary = "Verificar cuenta de usuario mediante token")
    public ResponseEntity<String> verifyUser(@RequestParam("token") String token) {
        boolean verified = userService.verifyUser(token);
        if (verified) {
            return ResponseEntity.ok("Cuenta verificada exitosamente Ya podés iniciar sesión.");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Token inválido o expirado");
        }
    }


    // endpoint request password reset
    @PostMapping("/password-reset/request")
    @Operation(summary = "user reset password")
    @ApiResponse(responseCode = "400", description = "Email not found", content = @Content)
    public ResponseEntity<Void> requestReset(@RequestBody EmailDTO email) {
        userService.requestPasswordReset(email.getEmail());
        return ResponseEntity.ok().build();
    }

    // endpoint set new password
    @PatchMapping("/password-reset")
    @Operation(summary = "new password applying")
    @ApiResponse(responseCode = "400", description = "Token expired", content = @Content)
    @ApiResponse(responseCode = "200", description = "new password reset correctly", content = @Content)
    public ResponseEntity<Void> resetPassword(@RequestBody PasswordResetDTO dto) {
        userService.resetPassword(dto.getToken(), dto.getNewPassword());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/staff")
    @Operation(summary = "Get all staff users")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<StaffUserDTO>> getAllStaffUsers() {
        List<StaffUserDTO> staffUsers = userService.getAllStaffUsers();
        return ResponseEntity.ok(staffUsers);
    }




}
