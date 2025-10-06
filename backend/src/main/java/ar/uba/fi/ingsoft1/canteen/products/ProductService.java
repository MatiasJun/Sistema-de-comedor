package ar.uba.fi.ingsoft1.canteen.products;

import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import ar.uba.fi.ingsoft1.canteen.combos.ComboRepository;
import ar.uba.fi.ingsoft1.canteen.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.canteen.ingredients.IngredientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
class ProductService {

    private final ProductRepository productRepository;
    private final IngredientRepository ingredientRepository;
    private final ComboRepository comboRepository;

    public List<ProductDTO> getProducts(ProductSearchDTO filter) {
        return productRepository
                .findByNameContaining(filter.name().orElse(""))
                .stream()
                .map(ProductDTO::new)
                .toList();
    }

    public Optional<ProductDTO> getProductById(long id) {
        return productRepository.findById(id).map(ProductDTO::new);
    }

    public ProductDTO createProduct(ProductCreateDTO data) {
        Set<Ingredient> ingredients = data.ingredientsId().stream()
                .map(id -> ingredientRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Ingrediente no encontrado: " + id)))
                .collect(Collectors.toSet());

        Set<Combo> combos = data.combosId().stream()
                .map(id -> comboRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Combo no encontrado: " + id)))
                .collect(Collectors.toSet());

        Product product = new Product(
                data.name(),
                data.description(),
                data.category(),
                data.price(),
                data.stock(),
                data.has_ingredients(),
                ingredients,
                combos
        );

        return new ProductDTO(productRepository.save(product));
    }


    public Optional<ProductDTO> updateProduct(Long id, ProductUpdateDTO update) {
        return productRepository.findById(id)
                .map(update::applyTo)
                .map(productRepository::save)
                .map(ProductDTO::new);
    }
}
