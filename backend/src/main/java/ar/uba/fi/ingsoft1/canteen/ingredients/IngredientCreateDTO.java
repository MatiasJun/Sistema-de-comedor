package ar.uba.fi.ingsoft1.canteen.ingredients;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public record IngredientCreateDTO (
    @NotNull String name,
    @NotNull int stock
){
    public Ingredient asIngredient (){
        return new Ingredient(name, stock);
    }
}

