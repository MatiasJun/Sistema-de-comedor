package ar.uba.fi.ingsoft1.canteen.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

public record EmailDTO(
        @Email
        @NotBlank
        @Getter
        String email
) {}
