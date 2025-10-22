package ar.uba.fi.ingsoft1.canteen.products;

import ar.uba.fi.ingsoft1.canteen.combos.ComboDTO;
import ar.uba.fi.ingsoft1.canteen.combos.ComboRepository;
import ar.uba.fi.ingsoft1.canteen.ingredients.IngredientRepository;
import ar.uba.fi.ingsoft1.canteen.offers.OfferDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;


@Service
@Transactional
@RequiredArgsConstructor
class ProductService {

    private final ProductRepository productRepository;
    private final IngredientRepository ingredientRepository;

    public List<ProductDTO> getProducts() {
        return productRepository
                .findByAvailableTrue()
                .stream()
                .map(ProductDTO::new)
                .toList();
    }

    public Optional<ProductDTO> getProductById(long id) {
        return productRepository.findById(id).map(ProductDTO::new);
    }

    public ProductDTO createProduct(ProductCreateDTO data) {

        Product product = data.asProduct(
                id -> ingredientRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Ingrediente no encontrado: " + id))
        );

        return new ProductDTO(productRepository.save(product));
    }


    public Optional<ProductDTO> updateProduct(Long id, ProductUpdateDTO update) {
        return productRepository.findById(id)
                .map(update::applyTo)
                .map(productRepository::save)
                .map(ProductDTO::new);
    }

    // andando, llamar al confirmar un pedido para checkear la disponibilidad del producto
    public Optional<ProductDTO> checkProductAvailable(Long id) {
        return productRepository.findById(id)
                .map(product -> {
                    product.checkAvailable();
                    return productRepository.save(product);
                })
                .map(ProductDTO::new);
    }

    public Optional<ProductDTO> setEnabled(Long id, boolean enabled) {
        return productRepository.findById(id)
                .map(product -> {
                    product.setAvailable(enabled);
                    return productRepository.save(product);
                })
                .map(ProductDTO::new);
    }


}
