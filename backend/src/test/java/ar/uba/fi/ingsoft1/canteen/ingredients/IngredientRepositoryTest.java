package ar.uba.fi.ingsoft1.canteen.ingredients;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class IngredientRepositoryTest {

    @Autowired
    private IngredientRepository repository;

    @Test
    void testSaveAndFindById() {
        Ingredient ingredient = new Ingredient("Lechuga", 25);

        Ingredient saved = repository.save(ingredient);
        assertThat(saved.getId()).isNotNull();

        Optional<Ingredient> found = repository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Lechuga");
        assertThat(found.get().getStock()).isEqualTo(25);
    }

    @Test
    void testFindByName() {
        repository.save(new Ingredient("Tomate", 40));

        Optional<Ingredient> found = repository.findByName("Tomate");

        assertThat(found).isPresent();
        assertThat(found.get().getStock()).isEqualTo(40);
    }

    @Test
    void testFindByNameNotFound() {
        Optional<Ingredient> result = repository.findByName("Cebolla");
        assertThat(result).isEmpty();
    }

    @Test
    void testUpdateStock() {
        Ingredient ingredient = repository.save(new Ingredient("Queso", 10));

        ingredient.setStock(15);
        repository.save(ingredient);

        Ingredient updated = repository.findById(ingredient.getId()).orElseThrow();
        assertThat(updated.getStock()).isEqualTo(15);
    }
}