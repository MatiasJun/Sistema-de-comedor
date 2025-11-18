package ar.uba.fi.ingsoft1.canteen.offers;

import java.util.Optional;

public record OfferUpdateDTO(
        Optional<String> description) {
    public Offer applyTo(Offer offer) {
        description.ifPresent(offer::setDescription);
        return offer;
    }
}
