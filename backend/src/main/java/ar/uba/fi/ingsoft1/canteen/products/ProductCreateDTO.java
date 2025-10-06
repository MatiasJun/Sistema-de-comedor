package ar.uba.fi.ingsoft1.canteen.products;

import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import ar.uba.fi.ingsoft1.canteen.ingredients.Ingredient;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

record ProductCreateDTO(
        @NotNull String name,
        @NotNull String description,
        @NotNull String category,
        @NotNull float price,
        @NotNull int stock,
        @NotNull boolean has_ingredients,
        Set<Long> ingredientsId,
        Set<Long> combosId

) {
    public Product asProduct(Function<Long, Ingredient> ingredientFinder, Function<Long, Combo> comboFinder) {
        Set<Ingredient> ingredients = ingredientsId.stream()
                .map(ingredientFinder)
                .collect(Collectors.toSet());

        Set<Combo> combos = combosId.stream()
                .map(comboFinder)
                .collect(Collectors.toSet());

        return new Product(name, description, category, price, stock, has_ingredients, ingredients, combos);
    }
}
