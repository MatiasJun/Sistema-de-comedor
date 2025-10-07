package ar.uba.fi.ingsoft1.canteen.products;

import ar.uba.fi.ingsoft1.canteen.ingredients.Ingredient;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductIngredient {

    @EmbeddedId
    private ProductIngredientId id = new ProductIngredientId();

    @ManyToOne
    @MapsId("productId")
    private Product product;

    @ManyToOne
    @MapsId("ingredientId")
    private Ingredient ingredient;

    @Column(nullable = false)
    private int quantity;

    public ProductIngredient(Product product, Ingredient ingredient, int quantity) {
            this.id = new ProductIngredientId(product.getId(), ingredient.getId());
            this.product = product;
            this.ingredient = ingredient;
            this.quantity = quantity;
    }
}

