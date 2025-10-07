package ar.uba.fi.ingsoft1.canteen.offers;


import java.util.Set;
import java.util.stream.Collectors;

public record OfferDTO(long id,
                String name,
                String description,
                float price,
                boolean available,
                Set<QuantityDTO> products,
                Set<QuantityDTO> combos
){
    public OfferDTO(Offer offer) {
        this(
                offer.getId(),
                offer.getName(),
                offer.getDescription(),
                offer.getPrice(),
                offer.isAvailable(),
                offer.getOfferProducts().stream()
                        .map(pp -> new QuantityDTO(pp.getId().getPromotionId(), pp.getQuantity()))
                        .collect(Collectors.toSet()),
                offer.getOfferProducts().stream()
                        .map(pp -> new QuantityDTO(pp.getId().getPromotionId(), pp.getQuantity()))
                        .collect(Collectors.toSet())
        );
    }
}
