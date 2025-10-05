package ar.uba.fi.ingsoft1.canteen.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

public record PasswordResetDTO(

        @Getter
        @NotBlank String token,

        @Getter
        @NotBlank
        @Size(min = 8, max = 20) String newPassword
) {}
