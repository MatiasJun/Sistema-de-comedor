package ar.uba.fi.ingsoft1.canteen.offers;

import java.util.Set;
import java.util.stream.Collectors;

public record OfferDTO(
        long id,
        String name,
        String description,
        float price,
        boolean available,
        Set<QuantityDTO> products,
        Set<QuantityDTO> combos
) {
    public OfferDTO(Offer offer) {
        this(
                offer.getId(),
                offer.getName(),
                offer.getDescription(),
                offer.getPrice(),
                offer.isAvailable(),
                // 🧩 Productos asociados a la oferta
                offer.getOfferProducts().stream()
                        .map(op -> new QuantityDTO(
                                op.getProduct().getId(),
                                op.getQuantity()
                        ))
                        .collect(Collectors.toSet()),
                // 🧩 Combos asociados a la oferta
                offer.getOfferCombos().stream()
                        .map(oc -> new QuantityDTO(
                                oc.getCombo().getId(),
                                oc.getQuantity()
                        ))
                        .collect(Collectors.toSet())
        );
    }
}
