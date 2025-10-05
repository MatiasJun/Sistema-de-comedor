package ar.uba.fi.ingsoft1.canteen.user;

import jakarta.validation.constraints.NotNull;

public record UserAccessUpdateDTO(
        @NotNull Boolean hasAccess
) {}

