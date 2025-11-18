package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.offers.Offer;

public record OrderOfferDTO(
        long offerId,
        String name,
        String description,
        Double discount) {

    public static OrderOfferDTO fromOfferWithDiscount(Offer offer, Double discount) {
        return new OrderOfferDTO(
                offer.getId(),
                offer.getName(),
                offer.getDescription(),
                discount);
    }
}
