package ar.uba.fi.ingsoft1.canteen.user.dto;

import ar.uba.fi.ingsoft1.canteen.user.UserAccessUpdateDTO;
import org.junit.jupiter.api.Test;

import static ar.uba.fi.ingsoft1.canteen.ValidationTestUtils.*;

class UserAccessUpdateDTOTest {

    @Test
    void shouldBeValidWhenHasAccessIsNotNull() {
        var dto = new UserAccessUpdateDTO(true);
        assertValid(dto);
    }

    @Test
    void shouldFailWhenHasAccessIsNull() {
        var dto = new UserAccessUpdateDTO(null);
        assertInvalidField(dto, "hasAccess");
    }
}
