package ar.uba.fi.ingsoft1.canteen.ingredients.dto;

import ar.uba.fi.ingsoft1.canteen.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.canteen.ingredients.IngredientDTO;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class IngredientDTOTest {

    @Test
    void testConstructorFromIngredient() {
        Ingredient ingredient = new Ingredient(1L, "Tomate", 50);
        IngredientDTO dto = new IngredientDTO(ingredient);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.name()).isEqualTo("Tomate");
        assertThat(dto.stock()).isEqualTo(50);
    }

    @Test
    void testFieldsAreAccessible() {
        IngredientDTO dto = new IngredientDTO(2L, "Lechuga", 30);

        assertThat(dto.id()).isEqualTo(2L);
        assertThat(dto.name()).isEqualTo("Lechuga");
        assertThat(dto.stock()).isEqualTo(30);
    }
}
