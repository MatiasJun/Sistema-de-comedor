package ar.uba.fi.ingsoft1.canteen.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

class SessionRestControllerTest {

    @Mock
    private UserService userService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        SessionRestController controller = new SessionRestController(userService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void loginReturnsCreatedWhenCredentialsAreValid() throws Exception {
        UserLoginDTO loginDTO = new UserLoginDTO("agustin", "pass");
        UserLoginResponseDTO response = new UserLoginResponseDTO("Juan","Perez", Role.STUDENT,"access123", "refresh456");

        when(userService.loginUser(any(UserLoginDTO.class))).thenReturn(Optional.of(response));

        mockMvc.perform(post("/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"mail": "user", "password": "pass"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(content().json("""
                        {"accessToken": "access123", "refreshToken": "refresh456"}
                        """));
    }

    @Test
    void loginReturnsUnauthorizedWhenCredentialsInvalid() throws Exception {
        when(userService.loginUser(any(UserLoginDTO.class))).thenReturn(Optional.empty());

        mockMvc.perform(post("/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"mail": "baduser", "password": "wrong"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshReturnsOkWhenTokenValid() throws Exception {
        RefreshDTO refreshDTO = new RefreshDTO("refreshToken");

        TokenDTO tokenResponse = new TokenDTO("newAccessToken", "newRefreshToken");

        when(userService.refresh(any(RefreshDTO.class))).thenReturn(Optional.of(tokenResponse));

        mockMvc.perform(put("/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken": "refreshToken"}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"accessToken": "newAccessToken"}
                        """));
    }

    @Test
    void refreshReturnsUnauthorizedWhenTokenInvalid() throws Exception {
        when(userService.refresh(any(RefreshDTO.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken": "invalidToken"}
                                """))
                .andExpect(status().isUnauthorized());
    }
}
