package ar.uba.fi.ingsoft1.canteen.products;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ProductUpdateDTOTest {

    @Test
    void applyTo_withPricePresent_shouldUpdateProductPrice() {
        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);
        ProductUpdateDTO dto = new ProductUpdateDTO(Optional.of(600.0f));

        Product result = dto.applyTo(product);

        assertEquals(600.0f, result.getPrice());
        assertSame(product, result);
    }

    @Test
    void applyTo_withPriceEmpty_shouldNotUpdateProductPrice() {
        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new HashSet<>(), true);
        float originalPrice = product.getPrice();
        ProductUpdateDTO dto = new ProductUpdateDTO(Optional.empty());

        Product result = dto.applyTo(product);

        assertEquals(originalPrice, result.getPrice());
        assertSame(product, result);
    }

    @Test
    void constructor_shouldCreateDTOWithPrice() {
        ProductUpdateDTO dto = new ProductUpdateDTO(Optional.of(700.0f));

        assertTrue(dto.price().isPresent());
        assertEquals(700.0f, dto.price().get());
    }
}
