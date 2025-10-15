package ar.uba.fi.ingsoft1.canteen.offers;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import jakarta.validation.constraints.NotNull;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public record OfferCreateDTO(
        @NotNull String name,
        @NotNull String description,
        @NotNull float price,
        @NotNull boolean available,
        Set<QuantityDTO> products,
        Set<QuantityDTO> combos
) {


    public Offer asOffer(Function<Long, Product> productFinder,
                         Function<Long, Combo> comboFinder) {

        Offer offer = new Offer(name, description, price, available);

        if (products != null) {
            Set<OfferProduct> offerProducts = products.stream()
                    .map(pq -> new OfferProduct(
                            offer,
                            productFinder.apply(pq.id()),
                            pq.quantity()
                    ))
                    .collect(Collectors.toCollection(HashSet::new));
            offer.setOfferProducts(offerProducts);
        }

        if (combos != null) {
            Set<OfferCombo> offerCombos = combos.stream()
                    .map(cq -> new OfferCombo(
                            offer,
                            comboFinder.apply(cq.id()),
                            cq.quantity()
                    ))
                    .collect(Collectors.toCollection(HashSet::new));
            offer.setOfferCombos(offerCombos);
        }

        return offer;
    }
}


