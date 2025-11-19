package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ComboCreateDTOTest {

    @Test
    void asCombo_shouldCreateComboWithCorrectFields() {
        Set<ProductQuantityDTO> products = new HashSet<>();
        products.add(new ProductQuantityDTO(1L, 2));
        products.add(new ProductQuantityDTO(2L, 1));

        ComboCreateDTO dto = new ComboCreateDTO(
                "Combo Pizza",
                "Pizza with drink",
                800.0f,
                true,
                products);

        Product pizza = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);
        pizza.setId(1L);
        Product drink = new Product("Cola", "Refreshing", "Drink", 200.0f, new HashSet<>(), true);
        drink.setId(2L);

        Combo combo = dto.asCombo(id -> id == 1L ? pizza : drink);

        assertEquals("Combo Pizza", combo.getName());
        assertEquals("Pizza with drink", combo.getDescription());
        assertEquals(800.0f, combo.getPrice());
        assertTrue(combo.isAvailable());
        assertEquals(2, combo.getComboProducts().size());
    }

    @Test
    void productQuantityDTO_shouldStoreProductIdAndQuantity() {
        ProductQuantityDTO dto = new ProductQuantityDTO(10L, 5);

        assertEquals(10L, dto.productId());
        assertEquals(5, dto.quantity());
    }
}
