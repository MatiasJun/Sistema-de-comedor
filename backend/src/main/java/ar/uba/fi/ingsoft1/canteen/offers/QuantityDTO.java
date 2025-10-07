package ar.uba.fi.ingsoft1.canteen.offers;

import jakarta.validation.constraints.NotNull;

record QuantityDTO(
        @NotNull Long id,
        @NotNull int quantity
) {
}
