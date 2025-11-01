package ar.uba.fi.ingsoft1.canteen.ingredients;

import ar.uba.fi.ingsoft1.canteen.products.ProductRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class IngredientServiceTest {

    private final IngredientRepository repository = mock(IngredientRepository.class);
    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final IngredientService service = new IngredientService(repository, productRepository);

    @Test
    void testGetIngredientsReturnsListOfDTOs() {
        when(repository.findAll()).thenReturn(List.of(
                new Ingredient(1L, "Tomate", 50),
                new Ingredient(2L, "Lechuga", 30)
        ));

        List<IngredientDTO> result = service.getIngredients();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).name()).isEqualTo("Tomate");
        assertThat(result.get(1).stock()).isEqualTo(30);
        verify(repository).findAll();
    }

    @Test
    void testCreateIngredientSuccessfully() {
        IngredientCreateDTO dto = new IngredientCreateDTO("Queso", 10);
        Ingredient saved = new Ingredient(1L, "Queso", 10);

        when(repository.findByName("Queso")).thenReturn(Optional.empty());
        when(repository.save(any(Ingredient.class))).thenReturn(saved);

        IngredientDTO result = service.createIngredient(dto);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Queso");
        assertThat(result.stock()).isEqualTo(10);

        ArgumentCaptor<Ingredient> captor = ArgumentCaptor.forClass(Ingredient.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Queso");
    }

    @Test
    void testCreateIngredientThrowsWhenDuplicateName() {
        IngredientCreateDTO dto = new IngredientCreateDTO("Harina", 20);
        when(repository.findByName("Harina")).thenReturn(Optional.of(new Ingredient(1L, "Harina", 20)));

        assertThatThrownBy(() -> service.createIngredient(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ya se encuentra en el stock");

        verify(repository, never()).save(any());
    }

    @Test
    void testUpdateIngredientWhenExists() {
        Ingredient existing = new Ingredient(1L, "Pan", 5);
        IngredientUpdateDTO update = new IngredientUpdateDTO(Optional.of(15));
        Ingredient afterUpdate = new Ingredient(1L, "Pan", 15);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any())).thenReturn(afterUpdate);

        Optional<IngredientDTO> result = service.updateIngredient(1L, update);

        assertThat(result).isPresent();
        assertThat(result.get().stock()).isEqualTo(15);
        verify(repository).save(existing);
    }

    @Test
    void testUpdateIngredientReturnsEmptyIfNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        IngredientUpdateDTO update = new IngredientUpdateDTO(Optional.of(10));

        Optional<IngredientDTO> result = service.updateIngredient(99L, update);

        assertThat(result).isEmpty();
        verify(repository, never()).save(any());
    }
}
