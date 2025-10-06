package ar.uba.fi.ingsoft1.canteen.ingredients;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

record IngredientCreateDTO (
    @NotNull String name,
    @NotNull int stock,
    Set<Long> productsId
){
    public Ingredient asIngredient(Function<Long, Product> productFinder) {
        Set<Product> products = productsId.stream()
                .map(productFinder)
                .collect(Collectors.toSet());

        return new Ingredient(name, stock, products);
    }
}

