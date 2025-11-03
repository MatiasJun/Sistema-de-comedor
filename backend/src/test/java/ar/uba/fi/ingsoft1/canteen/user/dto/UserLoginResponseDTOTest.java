package ar.uba.fi.ingsoft1.canteen.user.dto;

import ar.uba.fi.ingsoft1.canteen.user.Role;
import ar.uba.fi.ingsoft1.canteen.user.UserLoginResponseDTO;
import org.junit.jupiter.api.Test;

import static ar.uba.fi.ingsoft1.canteen.ValidationTestUtils.*;

class UserLoginResponseDTOTest {

    private UserLoginResponseDTO validDto() {
        return new UserLoginResponseDTO(
                1L,
                "Juan",
                "Perez",
                Role.STUDENT,
                "access-token-abc123",
                "refresh-token-xyz456"
        );
    }

    @Test
    void shouldBeValidWhenAllFieldsAreCorrect() {
        assertValid(validDto());
    }

    @Test
    void shouldFailWhenNameIsBlank() {
        var dto = new UserLoginResponseDTO(1L, " ", "Perez", Role.STUDENT, "access", "refresh");
        assertInvalidField(dto, "name");
    }

    @Test
    void shouldFailWhenSurnameIsBlank() {
        var dto = new UserLoginResponseDTO(1L, "Juan", "", Role.STUDENT, "access", "refresh");
        assertInvalidField(dto, "surname");
    }

    @Test
    void shouldFailWhenRoleIsNull() {
        var dto = new UserLoginResponseDTO(1L, "Juan", "Perez", null, "access", "refresh");
        assertInvalidField(dto, "role");
    }

    @Test
    void shouldFailWhenAccessTokenIsBlank() {
        var dto = new UserLoginResponseDTO(1L, "Juan", "Perez", Role.STUDENT, " ", "refresh");
        assertInvalidField(dto, "accessToken");
    }

    @Test
    void shouldFailWhenRefreshTokenIsBlank() {
        var dto = new UserLoginResponseDTO(1L, "Juan", "Perez", Role.STUDENT, "access", "");
        assertInvalidField(dto, "refreshToken");
    }
}
