package ar.uba.fi.ingsoft1.canteen.promotions;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

record PromotionCreateDTO(
        @NotNull String name,
        @NotNull String description,
        @NotNull float price,
        @NotNull boolean available,
        Set<QuantityDTO> products,
        Set<QuantityDTO> combos
) {

    public Promotion asPromotion(Function<Long, Product> productFinder,
                                 Function<Long, Combo> comboFinder) {

        Promotion promotion = new Promotion(name, description, price, available);

        if (products != null) {
            Set<PromotionProduct> promotionProducts = products.stream()
                    .map(pq -> new PromotionProduct(
                            promotion,
                            productFinder.apply(pq.id()),
                            pq.quantity()
                    ))
                    .collect(Collectors.toSet());
            promotion.setPromotionProducts(promotionProducts);
        }

        if (combos != null) {
            Set<PromotionCombo> promotionCombos = combos.stream()
                    .map(cq -> new PromotionCombo(
                            promotion,
                            comboFinder.apply(cq.id()),
                            cq.quantity()
                    ))
                    .collect(Collectors.toSet());
            promotion.setPromotionCombos(promotionCombos);
        }

        return promotion;
    }
}
