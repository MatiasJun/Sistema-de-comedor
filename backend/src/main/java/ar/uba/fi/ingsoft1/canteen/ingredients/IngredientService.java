package ar.uba.fi.ingsoft1.canteen.ingredients;

import ar.uba.fi.ingsoft1.canteen.products.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class IngredientService {

    private final IngredientRepository ingredientRepository;
    private final ProductRepository productRepository;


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
                .map(existing -> {
                    Ingredient updated = update.applyTo(existing);
                    Ingredient saved = ingredientRepository.save(updated);

                    //updateProductsAvailability(saved);
                    return new IngredientDTO(saved);
                });
    }
/*
    private void updateProductsAvailability(Ingredient ingredient) {
        List<Product> allProducts = productRepository.findAll();
        List<Product> toSave = new ArrayList<>();

        for (Product product : allProducts) {
            boolean usesIngredient = product.getProductIngredients()
                    .stream()
                    .anyMatch(pi -> pi.getIngredient().getId().equals(ingredient.getId()));

            if (!usesIngredient) continue;

            //product.recalculateStock();
            toSave.add(product);
        }

        if (!toSave.isEmpty()) {
            productRepository.saveAll(toSave);
        }
    }*/



}
