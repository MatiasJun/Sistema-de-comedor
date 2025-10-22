package ar.uba.fi.ingsoft1.canteen.ingredients.dto;

import ar.uba.fi.ingsoft1.canteen.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.canteen.ingredients.IngredientUpdateDTO;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class IngredientUpdateDTOTest {

    @Test
    void testApplyToUpdatesStockWhenPresent() {
        Ingredient ingredient = new Ingredient(1L, "Aceite", 10);
        IngredientUpdateDTO dto = new IngredientUpdateDTO(Optional.of(20));

        Ingredient updated = dto.applyTo(ingredient);

        assertThat(updated.getStock()).isEqualTo(20);
    }

    @Test
    void testApplyToDoesNothingWhenStockEmpty() {
        Ingredient ingredient = new Ingredient(1L, "Vinagre", 5);
        IngredientUpdateDTO dto = new IngredientUpdateDTO(Optional.empty());

        Ingredient updated = dto.applyTo(ingredient);

        assertThat(updated.getStock()).isEqualTo(5);
    }
}
