package ar.uba.fi.ingsoft1.canteen.products;

import ar.uba.fi.ingsoft1.canteen.ingredients.Ingredient;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ProductCreateDTOTest {

    @Test
    void asProduct_shouldCreateProductWithCorrectFields() {
        Set<IngredientQuantityDTO> ingredients = new HashSet<>();
        ingredients.add(new IngredientQuantityDTO(1L, 2));
        ingredients.add(new IngredientQuantityDTO(2L, 3));

        ProductCreateDTO dto = new ProductCreateDTO(
                "Pizza",
                "Delicious pizza",
                "Food",
                500.0f,
                ingredients,
                Set.of(),
                true);

        Ingredient ing1 = new Ingredient("Tomato", 100);
        ing1.setId(1L);
        Ingredient ing2 = new Ingredient("Cheese", 50);
        ing2.setId(2L);

        Product product = dto.asProduct(id -> id == 1L ? ing1 : ing2);

        assertEquals("Pizza", product.getName());
        assertEquals("Delicious pizza", product.getDescription());
        assertEquals("Food", product.getCategory());
        assertEquals(500.0f, product.getPrice());
        assertTrue(product.isAvailable());
        assertEquals(2, product.getProductIngredients().size());
    }

    @Test
    void ingredientQuantityDTO_shouldStoreIngredientIdAndQuantity() {
        IngredientQuantityDTO dto = new IngredientQuantityDTO(5L, 10);

        assertEquals(5L, dto.ingredientId());
        assertEquals(10, dto.quantity());
    }
}
