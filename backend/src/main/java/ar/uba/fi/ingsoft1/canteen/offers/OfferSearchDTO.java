package ar.uba.fi.ingsoft1.canteen.offers;

import java.util.Optional;

public record OfferSearchDTO(
        Optional<String> name
) {
}