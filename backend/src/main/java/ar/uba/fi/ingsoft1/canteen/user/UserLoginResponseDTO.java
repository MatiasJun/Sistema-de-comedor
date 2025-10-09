package ar.uba.fi.ingsoft1.canteen.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


public record  UserLoginResponseDTO(
        @NotBlank String name,
        @NotBlank String surname,
        @NotNull Role role,
        @NotBlank String accessToken,
        @NotBlank String refreshToken)
{}
