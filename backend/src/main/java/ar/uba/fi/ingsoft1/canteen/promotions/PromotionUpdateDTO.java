package ar.uba.fi.ingsoft1.canteen.promotions;

import java.util.Optional;

record IngredientUpdateDTO (
        Optional<String> description,
        Optional<Float> price
) {
    public Promotion applyTo(Promotion promotion) {
        description.ifPresent(promotion::setDescription);
        price.ifPresent(promotion::setPrice);
        return promotion;
    }
}
