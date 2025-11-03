package ar.uba.fi.ingsoft1.canteen.user;

import ar.uba.fi.ingsoft1.canteen.config.security.JwtService;
import ar.uba.fi.ingsoft1.canteen.config.security.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserRestController.class)
@AutoConfigureMockMvc
@Import(SecurityConfig.class)
class UserRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @Autowired
    private ObjectMapper objectMapper;

    // -------------------- SIGNUP --------------------
    @Test
    void signUpShouldReturnCreatedWhenUserIsNew() throws Exception {
        TokenDTO token = new TokenDTO("access-token", "refresh-token");
        when(userService.createUser(any(UserCreateDTO.class))).thenReturn(Optional.of(token));

        UserCreateDTO dto = new UserCreateDTO(
                "test@example.com",
                "Juan",
                "Perez",
                "Calle 123",
                25,
                Gender.MALE,
                "password123",
                Role.STUDENT
        );

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"));
    }

    @Test
    void signUpShouldReturnConflictWhenUserExists() throws Exception {
        when(userService.createUser(any(UserCreateDTO.class))).thenReturn(Optional.empty());

        UserCreateDTO dto = new UserCreateDTO(
                "test@example.com",
                "Juan",
                "Perez",
                "Calle 123",
                25,
                Gender.MALE,
                "password123",
                Role.STUDENT
        );

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict());
    }

    // -------------------- LOGIN --------------------
    @Test
    void loginShouldReturnOkWhenCredentialsAreValid() throws Exception {
        UserLoginResponseDTO responseDTO = new UserLoginResponseDTO(
                1L, "Juan", "Perez", Role.STUDENT, "access-token", "refresh-token"
        );
        when(userService.loginUser(any(UserLoginDTO.class))).thenReturn(Optional.of(responseDTO));

        UserLoginDTO loginDTO = new UserLoginDTO("test@example.com", "password123");

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Juan"))
                .andExpect(jsonPath("$.accessToken").value("access-token"));
    }

    @Test
    void loginShouldReturnUnauthorizedWhenCredentialsInvalid() throws Exception {
        when(userService.loginUser(any(UserLoginDTO.class))).thenReturn(Optional.empty());

        UserLoginDTO loginDTO = new UserLoginDTO("test@example.com", "wrongpassword");

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isUnauthorized());
    }

    // -------------------- LOGOUT --------------------
    @Test
    void logoutShouldReturnOkWhenRefreshTokenProvided() throws Exception {
        doNothing().when(userService).userLogout(anyString());
        TokenDTO tokenDTO = new TokenDTO("access", "refresh");

        mockMvc.perform(post("/users/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tokenDTO)))
                .andExpect(status().isOk());
    }

    @Test
    void logoutShouldReturnUnauthorizedWhenRefreshTokenNull() throws Exception {
        TokenDTO tokenDTO = new TokenDTO("access", null);

        mockMvc.perform(post("/users/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tokenDTO)))
                .andExpect(status().isUnauthorized());
    }

    // -------------------- UPDATE ACCESS --------------------
    @Test
    @WithMockUser(authorities = "ADMIN")
    void updateAccessByIdShouldReturnOkWhenUserExists() throws Exception {
        User user = new User("mail@test.com", "Juan", "Perez", "pass", "Calle 1", 25, Gender.MALE, Role.STUDENT);
        when(userService.updateUserAccessById(any(Long.class), any(Boolean.class))).thenReturn(Optional.of(user));

        UserAccessUpdateDTO accessDTO = new UserAccessUpdateDTO(true);

        mockMvc.perform(patch("/users/1/system-access")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(accessDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mail").value("mail@test.com"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void updateAccessByIdShouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        when(userService.updateUserAccessById(any(Long.class), any(Boolean.class))).thenReturn(Optional.empty());

        UserAccessUpdateDTO accessDTO = new UserAccessUpdateDTO(true);

        mockMvc.perform(patch("/users/999/system-access")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(accessDTO)))
                .andExpect(status().isNotFound());
    }

    // -------------------- VERIFICATION --------------------
    @Test
    void verifyUserShouldReturnOkWhenTokenValid() throws Exception {
        when(userService.verifyUser(anyString())).thenReturn(true);

        mockMvc.perform(get("/users/verify").param("token", "valid-token"))
                .andExpect(status().isOk())
                .andExpect(content().string("Cuenta verificada exitosamente Ya podés iniciar sesión."));
    }

    @Test
    void verifyUserShouldReturnBadRequestWhenTokenInvalid() throws Exception {
        when(userService.verifyUser(anyString())).thenReturn(false);

        mockMvc.perform(get("/users/verify").param("token", "invalid-token"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Token inválido o expirado"));
    }

    // -------------------- FORWARD VERIFICATION --------------------
    @Test
    void forwardVerificationShouldReturnOkIfMailSent() throws Exception {
        when(userService.resendVerificationMail(anyString())).thenReturn(true);

        mockMvc.perform(post("/users/forward-verification")
                        .param("mail", "mail@test.com"))
                .andExpect(status().isOk())
                .andExpect(content().string("Correo de verificación reenviado."));
    }

    @Test
    void forwardVerificationShouldReturnNotFoundIfMailNotSent() throws Exception {
        when(userService.resendVerificationMail(anyString())).thenReturn(false);

        mockMvc.perform(post("/users/forward-verification")
                        .param("mail", "mail@test.com"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Usuario no encontrado o ya verificado."));
    }

    // -------------------- PASSWORD RESET --------------------
    @Test
    void requestPasswordResetShouldReturnOk() throws Exception {
        doNothing().when(userService).requestPasswordReset(anyString());

        EmailDTO emailDTO = new EmailDTO("mail@test.com");

        mockMvc.perform(post("/users/password-reset/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emailDTO)))
                .andExpect(status().isOk());
    }

    @Test
    void resetPasswordShouldReturnOk() throws Exception {
        doNothing().when(userService).resetPassword(anyString(), anyString());

        PasswordResetDTO resetDTO = new PasswordResetDTO("token123", "newpassword");

        mockMvc.perform(patch("/users/password-reset")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resetDTO)))
                .andExpect(status().isOk());
    }

    // -------------------- GET STAFF USERS --------------------
    @Test
    @WithMockUser(authorities = "ADMIN")
    void getAllStaffUsers_WithAdminRole_ShouldReturnOk() throws Exception {
        // Prepare test data
        List<StaffUserDTO> staffUsers = List.of(
            new StaffUserDTO(1L, "Active", "Staff", "active@staff.com", true),
            new StaffUserDTO(2L, "Inactive", "Staff", "inactive@staff.com", false)
        );
        
        when(userService.getAllStaffUsers()).thenReturn(staffUsers);

        // Perform request and verify
        mockMvc.perform(get("/users/staff"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Active"))
                .andExpect(jsonPath("$[0].hasAccess").value(true))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Inactive"))
                .andExpect(jsonPath("$[1].hasAccess").value(false));
    }

    @Test
    @WithMockUser(authorities = "STUDENT")
    void getAllStaffUsers_WithoutAdminRole_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/users/staff"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getAllStaffUsers_WithEmptyList_ShouldReturnOkWithEmptyArray() throws Exception {
        when(userService.getAllStaffUsers()).thenReturn(List.of());

        mockMvc.perform(get("/users/staff"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
