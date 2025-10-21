package ar.uba.fi.ingsoft1.canteen.orders;

import jakarta.validation.constraints.NotNull;

public record ComboQuantityDTO(
        @NotNull Long comboId,
        @NotNull int quantity
) {}
