package ar.uba.fi.ingsoft1.canteen.promotions;

import jakarta.validation.constraints.NotNull;

record QuantityDTO(
        @NotNull Long id,
        @NotNull int quantity
) {
}
