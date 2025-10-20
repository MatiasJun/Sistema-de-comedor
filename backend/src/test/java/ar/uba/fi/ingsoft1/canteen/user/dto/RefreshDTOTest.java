package ar.uba.fi.ingsoft1.canteen.user.dto;

import ar.uba.fi.ingsoft1.canteen.user.RefreshDTO;
import org.junit.jupiter.api.Test;
import static ar.uba.fi.ingsoft1.canteen.ValidationTestUtils.*;

class RefreshDTOTest {

    private RefreshDTO validDto() {
        return new RefreshDTO("refresh-token-abc");
    }

    @Test
    void validRefreshDTOShouldPassValidation() {
        assertValid(validDto());
    }

    @Test
    void refreshDTOShouldFailIfTokenIsBlank() {
        var dto = new RefreshDTO("");
        assertInvalidField(dto, "refreshToken");
    }
}
