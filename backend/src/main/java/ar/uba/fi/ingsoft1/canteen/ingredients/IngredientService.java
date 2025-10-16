package ar.uba.fi.ingsoft1.canteen.ingredients;

import ar.uba.fi.ingsoft1.canteen.products.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class IngredientService {

    private final IngredientRepository ingredientRepository;


    public List<IngredientDTO> getIngredients() {
        return ingredientRepository
                .findAll()
                .stream()
                .map(IngredientDTO::new)
                .toList();
    }


    public IngredientDTO createIngredient(IngredientCreateDTO data) {

        if (ingredientRepository.findByName(data.name()).isPresent()) {
            throw new IllegalArgumentException("Este ingrediente ya se encuentra en el stock.");
        }

        Ingredient ingredient = data.asIngredient();
        return new IngredientDTO(ingredientRepository.save(ingredient));
    }


    public Optional<IngredientDTO> updateIngredient(Long id, IngredientUpdateDTO update) {
        return ingredientRepository.findById(id)
                .map(update::applyTo)
                .map(ingredientRepository::save)
                .map(IngredientDTO::new);
    }

}
