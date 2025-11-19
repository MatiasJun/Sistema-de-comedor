package ar.uba.fi.ingsoft1.canteen.combos;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ComboUpdateDTOTest {

    @Test
    void applyTo_withPricePresent_shouldUpdateComboPrice() {
        Combo combo = new Combo("Combo", "Description", 500.0f, true, new HashSet<>());
        ComboUpdateDTO dto = new ComboUpdateDTO(Optional.of(600.0f));

        Combo result = dto.applyTo(combo);

        assertEquals(600.0f, result.getPrice());
        assertSame(combo, result);
    }

    @Test
    void applyTo_withPriceEmpty_shouldNotUpdateComboPrice() {
        Combo combo = new Combo("Combo", "Description", 500.0f, true, new HashSet<>());
        float originalPrice = combo.getPrice();
        ComboUpdateDTO dto = new ComboUpdateDTO(Optional.empty());

        Combo result = dto.applyTo(combo);

        assertEquals(originalPrice, result.getPrice());
        assertSame(combo, result);
    }

    @Test
    void constructor_shouldCreateDTOWithPrice() {
        ComboUpdateDTO dto = new ComboUpdateDTO(Optional.of(700.0f));

        assertTrue(dto.price().isPresent());
        assertEquals(700.0f, dto.price().get());
    }
}
