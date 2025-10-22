package ar.uba.fi.ingsoft1.canteen.ingredients.dto;

import ar.uba.fi.ingsoft1.canteen.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.canteen.ingredients.IngredientCreateDTO;
import org.junit.jupiter.api.Test;
import java.util.Set;
import jakarta.validation.ConstraintViolation;

import static org.assertj.core.api.Assertions.assertThat;
import static ar.uba.fi.ingsoft1.canteen.ValidationTestUtils.*;

class IngredientCreateDTOTest {

    @Test
    void testValidDtoPassesValidation() {
        IngredientCreateDTO dto = new IngredientCreateDTO("Queso", 10);
        assertValid(dto);
    }

    @Test
    void testInvalidWhenNameIsNull() {
        IngredientCreateDTO dto = new IngredientCreateDTO(null, 10);
        assertInvalidField(dto, "name");
    }

    @Test
    void testInvalidWhenStockIsNull() {
        // Nota: el tipo es primitivo `int`, por lo que nunca puede ser null directamente,
        // pero si quisieras validar que stock no sea negativo, eso debería hacerse con otra anotación.
        IngredientCreateDTO dto = new IngredientCreateDTO("Pan", 0);
        Set<ConstraintViolation<IngredientCreateDTO>> violations = validate(dto);
        assertThat(violations).isEmpty();
    }

    @Test
    void testAsIngredientConvertsProperly() {
        IngredientCreateDTO dto = new IngredientCreateDTO("Harina", 25);
        Ingredient ingredient = dto.asIngredient();

        assertThat(ingredient.getName()).isEqualTo("Harina");
        assertThat(ingredient.getStock()).isEqualTo(25);
        assertThat(ingredient.getId()).isNull();
    }
}
