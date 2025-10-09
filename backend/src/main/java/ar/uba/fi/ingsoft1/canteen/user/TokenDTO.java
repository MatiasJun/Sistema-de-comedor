package ar.uba.fi.ingsoft1.canteen.user;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;


public record TokenDTO(
        @Getter
        @NotNull String accessToken,

        @Getter
        String refreshToken
) {
}
