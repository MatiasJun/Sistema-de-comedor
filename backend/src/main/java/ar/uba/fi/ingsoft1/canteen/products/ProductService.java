package ar.uba.fi.ingsoft1.canteen.products;

import ar.uba.fi.ingsoft1.canteen.ingredients.IngredientRepository;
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
        return productRepository.findAll().stream()
                .filter(product -> product.getStatus() == Status.HABILITADO)
                .map(ProductDTO::new)
                .toList();
    }

    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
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

        product.setStatus(Status.HABILITADO);

        return new ProductDTO(productRepository.save(product));
    }

    public Optional<ProductDTO> updateProduct(Long id, ProductUpdateDTO update) {
        return productRepository.findById(id)
                .map(update::applyTo)
                .map(productRepository::save)
                .map(ProductDTO::new);
    }

    public Optional<ProductDTO> setStatus(Long id, Status status) {
        return productRepository.findById(id)
                .map(product -> {
                    product.setStatus(status);
                    product.setAvailable(status == Status.HABILITADO);
                    return productRepository.save(product);
                })
                .map(ProductDTO::new);
    }

    public Optional<ProductDTO> setEnabled(Long id, boolean enabled) {
        return setStatus(id, enabled ? Status.HABILITADO : Status.DESHABILITADO);
    }
}
