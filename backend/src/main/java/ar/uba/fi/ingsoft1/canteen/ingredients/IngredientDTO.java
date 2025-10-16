package ar.uba.fi.ingsoft1.canteen.ingredients;

public record IngredientDTO (
    long id,
    String name,
    int stock
){

    public IngredientDTO(Ingredient ingredient) {
        this(ingredient.getId(), ingredient.getName(), ingredient.getStock());
    }
}
