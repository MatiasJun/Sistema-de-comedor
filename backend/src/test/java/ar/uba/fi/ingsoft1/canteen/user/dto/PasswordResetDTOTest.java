package ar.uba.fi.ingsoft1.canteen.user.dto;

import ar.uba.fi.ingsoft1.canteen.user.PasswordResetDTO;
import org.junit.jupiter.api.Test;
import static ar.uba.fi.ingsoft1.canteen.ValidationTestUtils.*;

class PasswordResetDTOTest {

    private PasswordResetDTO validDto() {
        return new PasswordResetDTO("reset-token-123", "newPassword1");
    }

    @Test
    void validPasswordResetDTOShouldPassValidation() {
        assertValid(validDto());
    }

    @Test
    void passwordResetDTOShouldFailIfTokenIsBlank() {
        var dto = new PasswordResetDTO("", "newPassword1");
        assertInvalidField(dto, "token");
    }

    @Test
    void passwordResetDTOShouldFailIfNewPasswordIsBlank() {
        var dto = new PasswordResetDTO("reset-token-123", "");
        assertInvalidField(dto, "newPassword");
    }

    @Test
    void passwordResetDTOShouldFailIfNewPasswordIsTooShort() {
        var dto = new PasswordResetDTO("reset-token-123", "short");
        assertInvalidField(dto, "newPassword");
    }

    @Test
    void passwordResetDTOShouldFailIfNewPasswordIsTooLong() {
        var dto = new PasswordResetDTO("reset-token-123", "thisPasswordIsWayTooLong123");
        assertInvalidField(dto, "newPassword");
    }
}
