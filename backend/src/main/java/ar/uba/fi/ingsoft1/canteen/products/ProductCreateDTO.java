package ar.uba.fi.ingsoft1.canteen.products;

import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import ar.uba.fi.ingsoft1.canteen.ingredients.Ingredient;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

record IngredientQuantityDTO(
        Long ingredientId,
        int quantity
) {}

record ProductCreateDTO(
        @NotNull String name,
        @NotNull String description,
        @NotNull String category,
        @NotNull float price,
        @NotNull Set<IngredientQuantityDTO> ingredients,
        Set<Long> combosId,
        @NotNull boolean available

) {
    public Product asProduct(Function<Long, Ingredient> ingredientFinder) {

        Product product = new Product(name, description, category, price, null, null, available);

        //Buscamos ingredientes que utiliza el producto dado (con su cantidad) y seteamos en el Set
        Set<ProductIngredient> relations = ingredients.stream()
                .map(iq -> new ProductIngredient(
                        product,
                        ingredientFinder.apply(iq.ingredientId()),
                        iq.quantity()
                ))
                .collect(Collectors.toSet());
        product.setProductIngredients(relations);

        product.recalculateStock(); // calcula el stock inicial basado en los ingredientes


        return product;
    }
}
