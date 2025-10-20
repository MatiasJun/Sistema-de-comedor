package ar.uba.fi.ingsoft1.canteen.user.dto;

import ar.uba.fi.ingsoft1.canteen.user.UserLoginDTO;
import org.junit.jupiter.api.Test;

import static ar.uba.fi.ingsoft1.canteen.ValidationTestUtils.*;

class UserLoginDTOTest {

    private UserLoginDTO validDto() {
        return new UserLoginDTO("mail@example.com", "password123");
    }

    @Test
    void shouldBeValidWhenFieldsAreCorrect() {
        assertValid(validDto());
    }

    @Test
    void shouldFailWhenMailIsBlank() {
        var dto = new UserLoginDTO("   ", "password123");
        assertInvalidField(dto, "mail");
    }

    @Test
    void shouldFailWhenPasswordIsBlank() {
        var dto = new UserLoginDTO("mail@example.com", "");
        assertInvalidField(dto, "password");
    }
}
