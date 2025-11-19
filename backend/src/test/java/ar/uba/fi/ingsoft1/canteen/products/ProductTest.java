package ar.uba.fi.ingsoft1.canteen.products;

import ar.uba.fi.ingsoft1.canteen.ingredients.Ingredient;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    void getAvailableStock_withMultipleIngredients_shouldReturnMinimumStock() {
        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);

        Ingredient tomato = new Ingredient("Tomato", 100);
        tomato.setId(1L);
        Ingredient cheese = new Ingredient("Cheese", 50);
        cheese.setId(2L);

        ProductIngredient pi1 = new ProductIngredient(product, tomato, 2); // Can make 50 pizzas
        ProductIngredient pi2 = new ProductIngredient(product, cheese, 5); // Can make 10 pizzas

        Set<ProductIngredient> ingredients = new HashSet<>();
        ingredients.add(pi1);
        ingredients.add(pi2);
        product.setProductIngredients(ingredients);

        assertEquals(10, product.getAvailableStock()); // Limited by cheese
    }

    @Test
    void getAvailableStock_withNoIngredients_shouldReturnZero() {
        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);

        assertEquals(0, product.getAvailableStock());
    }

    @Test
    void checkAvailable_withSufficientStock_shouldSetAvailableTrue() {
        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), false);

        Ingredient tomato = new Ingredient("Tomato", 100);
        ProductIngredient pi = new ProductIngredient(product, tomato, 2);
        Set<ProductIngredient> ingredients = new HashSet<>();
        ingredients.add(pi);
        product.setProductIngredients(ingredients);

        product.checkAvailable();

        assertTrue(product.isAvailable());
    }

    @Test
    void checkAvailable_withNoStock_shouldSetAvailableFalse() {
        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);

        Ingredient tomato = new Ingredient("Tomato", 0);
        ProductIngredient pi = new ProductIngredient(product, tomato, 2);
        Set<ProductIngredient> ingredients = new HashSet<>();
        ingredients.add(pi);
        product.setProductIngredients(ingredients);

        product.checkAvailable();

        assertFalse(product.isAvailable());
    }

    @Test
    void useIngredients_withSufficientStock_shouldDecreaseStock() {
        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);

        Ingredient tomato = new Ingredient("Tomato", 100);
        ProductIngredient pi = new ProductIngredient(product, tomato, 2);
        Set<ProductIngredient> ingredients = new HashSet<>();
        ingredients.add(pi);
        product.setProductIngredients(ingredients);

        product.useIngredients(5); // Use ingredients for 5 pizzas

        assertEquals(90, tomato.getStock()); // 100 - (2 * 5) = 90
    }

    @Test
    void useIngredients_withInsufficientStock_shouldThrowException() {
        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);

        Ingredient tomato = new Ingredient("Tomato", 5);
        ProductIngredient pi = new ProductIngredient(product, tomato, 2);
        Set<ProductIngredient> ingredients = new HashSet<>();
        ingredients.add(pi);
        product.setProductIngredients(ingredients);

        assertThrows(InsufficientIngredientStockException.class, () -> {
            product.useIngredients(10); // Try to use more than available
        });
    }

    @Test
    void restoreIngredients_shouldIncreaseStock() {
        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);

        Ingredient cheese = new Ingredient("Cheese", 50);
        ProductIngredient pi = new ProductIngredient(product, cheese, 3);
        Set<ProductIngredient> ingredients = new HashSet<>();
        ingredients.add(pi);
        product.setProductIngredients(ingredients);

        product.restoreIngredients(2); // Restore ingredients for 2 pizzas

        assertEquals(56, cheese.getStock()); // 50 + (3 * 2) = 56
    }

    @Test
    void constructor_shouldSetDefaultStatus() {
        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);

        assertEquals(Status.HABILITADO, product.getStatus());
    }

    @Test
    void constructor_shouldSetImageToNull() {
        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);

        assertNull(product.getImage());
    }
}
