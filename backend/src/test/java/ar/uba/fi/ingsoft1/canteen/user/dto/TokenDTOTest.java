package ar.uba.fi.ingsoft1.canteen.user.dto;

import ar.uba.fi.ingsoft1.canteen.user.TokenDTO;
import org.junit.jupiter.api.Test;
import static ar.uba.fi.ingsoft1.canteen.ValidationTestUtils.*;

class TokenDTOTest {

    private TokenDTO validDto() {
        return new TokenDTO("access-token-123", "refresh-token-456");
    }

    @Test
    void validTokenDTOShouldPassValidation() {
        assertValid(validDto());
    }

    @Test
    void tokenDTOShouldBeValidIfRefreshTokenIsNull() {
        var dto = new TokenDTO("access-token-123", null);
        assertValid(dto);
    }

    @Test
    void tokenDTOShouldFailIfAccessTokenIsNull() {
        var dto = new TokenDTO(null, "refresh-token-456");
        assertInvalidField(dto, "accessToken");
    }
}
