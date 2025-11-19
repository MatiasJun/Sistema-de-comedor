package ar.uba.fi.ingsoft1.canteen.products;

import ar.uba.fi.ingsoft1.canteen.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.canteen.ingredients.IngredientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private IngredientRepository ingredientRepository;

    @InjectMocks
    private ProductService productService;

    private Product availableProduct;
    private Product unavailableProduct;
    private Ingredient ingredient;

    @BeforeEach
    void setUp() {
        ingredient = new Ingredient();
        ingredient.setId(1L);
        ingredient.setName("Carne");
        ingredient.setStock(100);

        ProductIngredient productIngredient = new ProductIngredient();
        productIngredient.setIngredient(ingredient);
        productIngredient.setQuantity(2);

        availableProduct = new Product();
        availableProduct.setId(1L);
        availableProduct.setName("Hamburguesa");
        availableProduct.setDescription("Hamburguesa con queso");
        availableProduct.setCategory("Comidas");
        availableProduct.setPrice(500.0f);
        availableProduct.setAvailable(true);
        availableProduct.setStatus(Status.HABILITADO);
        availableProduct.setProductIngredients(Set.of(productIngredient));

        unavailableProduct = new Product();
        unavailableProduct.setId(2L);
        unavailableProduct.setName("Milanesa");
        unavailableProduct.setDescription("Milanesa con papas");
        unavailableProduct.setCategory("Comidas");
        unavailableProduct.setPrice(450.0f);
        unavailableProduct.setAvailable(false);
        unavailableProduct.setStatus(Status.DESHABILITADO);
    }

    @Test
    void getProducts_shouldReturnOnlyAvailableProducts() {
        when(productRepository.findAll()).thenReturn(Arrays.asList(availableProduct, unavailableProduct));

        List<ProductDTO> result = productService.getProducts();

        assertEquals(1, result.size());
        assertEquals("Hamburguesa", result.get(0).name());
        verify(productRepository).findAll();
    }

    @Test
    void getAllProducts_shouldReturnAllProducts() {
        when(productRepository.findAll()).thenReturn(Arrays.asList(availableProduct, unavailableProduct));

        List<ProductDTO> result = productService.getAllProducts();

        assertEquals(2, result.size());
        verify(productRepository).findAll();
    }

    @Test
    void getProductById_shouldReturnProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(availableProduct));

        Optional<ProductDTO> result = productService.getProductById(1L);

        assertTrue(result.isPresent());
        assertEquals("Hamburguesa", result.get().name());
        verify(productRepository).findById(1L);
    }

    @Test
    void getProductById_shouldReturnEmpty() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<ProductDTO> result = productService.getProductById(999L);

        assertFalse(result.isPresent());
    }

    @Test
    void createProduct_shouldCreateSuccessfully() {
        IngredientQuantityDTO ingredientDTO = new IngredientQuantityDTO(1L, 2);
        ProductCreateDTO createDTO = new ProductCreateDTO(
                "Pizza",
                "Pizza muzzarella",
                "Comidas",
                400.0f,
                Set.of(ingredientDTO),
                null,
                true);

        when(ingredientRepository.findById(1L)).thenReturn(Optional.of(ingredient));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(3L);
            return p;
        });

        ProductDTO result = productService.createProduct(createDTO);

        assertNotNull(result);
        assertEquals("Pizza", result.name());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProduct_shouldThrowExceptionWhenIngredientNotFound() {
        IngredientQuantityDTO ingredientDTO = new IngredientQuantityDTO(999L, 2);
        ProductCreateDTO createDTO = new ProductCreateDTO(
                "Pizza",
                "Pizza muzzarella",
                "Comidas",
                400.0f,
                Set.of(ingredientDTO),
                null,
                true);

        when(ingredientRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(createDTO));
    }

    @Test
    void updateProduct_shouldUpdateWhenExists() {
        ProductUpdateDTO updateDTO = new ProductUpdateDTO(Optional.of(550.0f));

        when(productRepository.findById(1L)).thenReturn(Optional.of(availableProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<ProductDTO> result = productService.updateProduct(1L, updateDTO);

        assertTrue(result.isPresent());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void updateProduct_shouldReturnEmptyWhenNotExists() {
        ProductUpdateDTO updateDTO = new ProductUpdateDTO(Optional.of(550.0f));

        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<ProductDTO> result = productService.updateProduct(999L, updateDTO);

        assertFalse(result.isPresent());
    }

    @Test
    void setStatus_shouldSetHabilitado() {
        when(productRepository.findById(2L)).thenReturn(Optional.of(unavailableProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<ProductDTO> result = productService.setStatus(2L, Status.HABILITADO);

        assertTrue(result.isPresent());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void setEnabled_shouldEnableProduct() {
        when(productRepository.findById(2L)).thenReturn(Optional.of(unavailableProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<ProductDTO> result = productService.setEnabled(2L, true);

        assertTrue(result.isPresent());
    }

    @Test
    void setEnabled_shouldDisableProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(availableProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<ProductDTO> result = productService.setEnabled(1L, false);

        assertTrue(result.isPresent());
    }
}