package ar.uba.fi.ingsoft1.canteen.user.dto;

import ar.uba.fi.ingsoft1.canteen.user.EmailDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static ar.uba.fi.ingsoft1.canteen.ValidationTestUtils.*;

@DisplayName("EmailDTO Validation Tests")
class EmailDTOTest {

    private EmailDTO validDto() {
        return new EmailDTO("valid@mail.com");
    }

    @Test
    void shouldBeValidWithCorrectEmail() {
        assertValid(validDto());
    }

    @Test
    void shouldFailWhenEmailIsBlank() {
        var dto = new EmailDTO(" ");
        assertInvalidField(dto, "email");
    }

    @Test
    void shouldFailWhenEmailIsInvalid() {
        var dto = new EmailDTO("not-an-email");
        assertInvalidField(dto, "email");
    }
}
