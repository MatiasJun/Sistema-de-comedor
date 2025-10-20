package ar.uba.fi.ingsoft1.canteen.ingredients;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class IngredientTest {

    @Test
    void testConstructorAndGetters() {
        Ingredient ingredient = new Ingredient("Tomate", 50);

        assertEquals("Tomate", ingredient.getName());
        assertEquals(50, ingredient.getStock());
        assertNull(ingredient.getId());
    }

    @Test
    void testSetters() {
        Ingredient ingredient = new Ingredient();
        ingredient.setName("Queso");
        ingredient.setStock(20);
        ingredient.setId(1L);

        assertEquals(1L, ingredient.getId());
        assertEquals("Queso", ingredient.getName());
        assertEquals(20, ingredient.getStock());
    }

    @Test
    void testEqualsAndHashCode() {
        Ingredient ing1 = new Ingredient(1L, "Harina", 100);
        Ingredient ing2 = new Ingredient(1L, "Harina", 100);

        assertEquals(ing1, ing2);
        assertEquals(ing1.hashCode(), ing2.hashCode());
    }

    @Test
    void testToString() {
        Ingredient ingredient = new Ingredient(1L, "Aceite", 10);
        String toString = ingredient.toString();

        assertTrue(toString.contains("Aceite"));
        assertTrue(toString.contains("10"));
    }
}
