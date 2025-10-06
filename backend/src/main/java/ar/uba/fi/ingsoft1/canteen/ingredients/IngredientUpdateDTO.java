package ar.uba.fi.ingsoft1.canteen.ingredients;

import java.util.Optional;

record IngredientUpdateDTO (
        Optional<Integer> stock
) {
    public Ingredient applyTo(Ingredient ingredient) {
        stock.ifPresent(ingredient::setStock);
        return ingredient;
    }
}
