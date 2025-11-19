package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import ar.uba.fi.ingsoft1.canteen.products.ProductIngredient;
import ar.uba.fi.ingsoft1.canteen.products.Status;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ComboTest {

    @Test
    void getAvailableStock_withMultipleProducts_shouldReturnMinimumStock() {
        Combo combo = new Combo("Combo1", "Description", 800.0f, true, new HashSet<>());

        // Product 1: Can make 20 units
        Product product1 = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);
        Ingredient ing1 = new Ingredient("Tomato", 40);
        ProductIngredient pi1 = new ProductIngredient(product1, ing1, 2);
        product1.setProductIngredients(Set.of(pi1));

        // Product 2: Can make 10 units
        Product product2 = new Product("Drink", "Refreshing", "Beverage", 200.0f, new HashSet<>(), true);
        Ingredient ing2 = new Ingredient("Sugar", 10);
        ProductIngredient pi2 = new ProductIngredient(product2, ing2, 1);
        product2.setProductIngredients(Set.of(pi2));

        ComboProduct cp1 = new ComboProduct(combo, product1, 1);
        ComboProduct cp2 = new ComboProduct(combo, product2, 1);
        combo.setComboProducts(Set.of(cp1, cp2));

        assertEquals(10, combo.getAvailableStock()); // Limited by product2
    }

    @Test
    void getAvailableStock_withNoProducts_shouldReturnZero() {
        Combo combo = new Combo("Combo1", "Description", 800.0f, true, new HashSet<>());

        assertEquals(0, combo.getAvailableStock());
    }

    @Test
    void checkAvailable_withSufficientStock_shouldSetAvailableTrue() {
        Combo combo = new Combo("Combo1", "Description", 800.0f, false, new HashSet<>());

        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);
        Ingredient ing = new Ingredient("Tomato", 100);
        ProductIngredient pi = new ProductIngredient(product, ing, 2);
        product.setProductIngredients(Set.of(pi));

        ComboProduct cp = new ComboProduct(combo, product, 1);
        combo.setComboProducts(Set.of(cp));

        combo.checkAvailable();

        assertTrue(combo.isAvailable());
    }

    @Test
    void checkAvailable_withNoStock_shouldSetAvailableFalse() {
        Combo combo = new Combo("Combo1", "Description", 800.0f, true, new HashSet<>());

        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);
        Ingredient ing = new Ingredient("Tomato", 0);
        ProductIngredient pi = new ProductIngredient(product, ing, 2);
        product.setProductIngredients(Set.of(pi));

        ComboProduct cp = new ComboProduct(combo, product, 1);
        combo.setComboProducts(Set.of(cp));

        combo.checkAvailable();

        assertFalse(combo.isAvailable());
    }

    @Test
    void constructor_shouldSetDefaultStatus() {
        Combo combo = new Combo("Combo1", "Description", 800.0f, true, new HashSet<>());

        assertEquals(Status.HABILITADO, combo.getStatus());
    }

    @Test
    void constructor_shouldSetImageToNull() {
        Combo combo = new Combo("Combo1", "Description", 800.0f, true, new HashSet<>());

        assertNull(combo.getImage());
    }

    @Test
    void useProducts_withSufficientStock_shouldDecreaseIngredientStock() {
        Combo combo = new Combo("Combo1", "Description", 800.0f, true, new HashSet<>());

        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);
        Ingredient tomato = new Ingredient("Tomato", 100);
        ProductIngredient pi = new ProductIngredient(product, tomato, 2);
        product.setProductIngredients(Set.of(pi));

        ComboProduct cp = new ComboProduct(combo, product, 3); // 3 pizzas per combo
        combo.setComboProducts(Set.of(cp));

        combo.useProducts();

        assertEquals(94, tomato.getStock()); // 100 - (2 * 3) = 94
    }

    @Test
    void useProducts_withInsufficientStock_shouldThrowException() {
        Combo combo = new Combo("Combo1", "Description", 800.0f, true, new HashSet<>());

        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);
        Ingredient tomato = new Ingredient("Tomato", 5);
        ProductIngredient pi = new ProductIngredient(product, tomato, 2);
        product.setProductIngredients(Set.of(pi));

        ComboProduct cp = new ComboProduct(combo, product, 10); // Requires 20 tomatoes, only 5 available
        combo.setComboProducts(Set.of(cp));

        assertThrows(InsuficientProductStockException.class, () -> {
            combo.useProducts();
        });
    }

    @Test
    void restoreProducts_shouldIncreaseIngredientStock() {
        Combo combo = new Combo("Combo1", "Description", 800.0f, true, new HashSet<>());

        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);
        Ingredient cheese = new Ingredient("Cheese", 50);
        ProductIngredient pi = new ProductIngredient(product, cheese, 3);
        product.setProductIngredients(Set.of(pi));

        ComboProduct cp = new ComboProduct(combo, product, 2); // 2 pizzas per combo
        combo.setComboProducts(Set.of(cp));

        combo.restoreProducts();

        assertEquals(56, cheese.getStock()); // 50 + (3 * 2) = 56
    }
}
