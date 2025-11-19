package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import ar.uba.fi.ingsoft1.canteen.products.ProductRepository;
import ar.uba.fi.ingsoft1.canteen.products.Status;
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
class ComboServiceTest {

    @Mock
    private ComboRepository comboRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ComboService comboService;

    private Combo enabledCombo;
    private Combo disabledCombo;
    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setName("Hamburguesa");
        product.setPrice(500.0f);

        ComboProduct comboProduct = new ComboProduct();
        comboProduct.setProduct(product);
        comboProduct.setQuantity(1);

        enabledCombo = new Combo();
        enabledCombo.setId(1L);
        enabledCombo.setName("Combo 1");
        enabledCombo.setDescription("Combo completo");
        enabledCombo.setPrice(800.0f);
        enabledCombo.setAvailable(true);
        enabledCombo.setStatus(Status.HABILITADO);
        enabledCombo.setComboProducts(Set.of(comboProduct));

        disabledCombo = new Combo();
        disabledCombo.setId(2L);
        disabledCombo.setName("Combo 2");
        disabledCombo.setDescription("Combo vegetariano");
        disabledCombo.setPrice(700.0f);
        disabledCombo.setAvailable(false);
        disabledCombo.setStatus(Status.DESHABILITADO);
    }

    @Test
    void getCombos_shouldReturnOnlyEnabled() {
        when(comboRepository.findAll()).thenReturn(Arrays.asList(enabledCombo, disabledCombo));

        List<ComboDTO> result = comboService.getCombos();

        assertEquals(1, result.size());
        assertEquals("Combo 1", result.get(0).name());
        verify(comboRepository).findAll();
    }

    @Test
    void getAllCombos_shouldReturnAll() {
        when(comboRepository.findAll()).thenReturn(Arrays.asList(enabledCombo, disabledCombo));

        List<ComboDTO> result = comboService.getAllCombos();

        assertEquals(2, result.size());
        verify(comboRepository).findAll();
    }

    @Test
    void getComboById_shouldReturnCombo() {
        when(comboRepository.findById(1L)).thenReturn(Optional.of(enabledCombo));

        Optional<ComboDTO> result = comboService.getComboById(1L);

        assertTrue(result.isPresent());
        assertEquals("Combo 1", result.get().name());
    }

    @Test
    void getComboById_shouldReturnEmpty() {
        when(comboRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<ComboDTO> result = comboService.getComboById(999L);

        assertFalse(result.isPresent());
    }

    @Test
    void createCombo_shouldCreateSuccessfully() {
        ProductQuantityDTO productDTO = new ProductQuantityDTO(1L, 1);
        ComboCreateDTO createDTO = new ComboCreateDTO(
                "Combo Premium",
                "Combo con postre",
                900.0f,
                true,
                Set.of(productDTO));

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(comboRepository.save(any(Combo.class))).thenAnswer(inv -> {
            Combo c = inv.getArgument(0);
            c.setId(3L);
            return c;
        });

        ComboDTO result = comboService.createCombo(createDTO);

        assertNotNull(result);
        assertEquals("Combo Premium", result.name());
        verify(comboRepository).save(any(Combo.class));
    }

    @Test
    void createCombo_shouldThrowWhenProductNotFound() {
        ProductQuantityDTO productDTO = new ProductQuantityDTO(999L, 1);
        ComboCreateDTO createDTO = new ComboCreateDTO(
                "Combo Premium",
                "Combo con postre",
                900.0f,
                true,
                Set.of(productDTO));

        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> comboService.createCombo(createDTO));
    }

    @Test
    void updateCombo_shouldUpdateWhenExists() {
        ComboUpdateDTO updateDTO = new ComboUpdateDTO(Optional.of(850.0f));

        when(comboRepository.findById(1L)).thenReturn(Optional.of(enabledCombo));
        when(comboRepository.save(any(Combo.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<ComboDTO> result = comboService.updateCombo(1L, updateDTO);

        assertTrue(result.isPresent());
        verify(comboRepository).save(any(Combo.class));
    }

    @Test
    void updateCombo_shouldReturnEmptyWhenNotExists() {
        ComboUpdateDTO updateDTO = new ComboUpdateDTO(Optional.of(850.0f));

        when(comboRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<ComboDTO> result = comboService.updateCombo(999L, updateDTO);

        assertFalse(result.isPresent());
    }

    @Test
    void setStatus_shouldSetHabilitado() {
        when(comboRepository.findById(2L)).thenReturn(Optional.of(disabledCombo));
        when(comboRepository.save(any(Combo.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<ComboDTO> result = comboService.setStatus(2L, Status.HABILITADO);

        assertTrue(result.isPresent());
        verify(comboRepository).save(any(Combo.class));
    }

    @Test
    void setEnabled_shouldEnableCombo() {
        when(comboRepository.findById(2L)).thenReturn(Optional.of(disabledCombo));
        when(comboRepository.save(any(Combo.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<ComboDTO> result = comboService.setEnabled(2L, true);

        assertTrue(result.isPresent());
    }

    @Test
    void setEnabled_shouldDisableCombo() {
        when(comboRepository.findById(1L)).thenReturn(Optional.of(enabledCombo));
        when(comboRepository.save(any(Combo.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<ComboDTO> result = comboService.setEnabled(1L, false);

        assertTrue(result.isPresent());
    }

    @Test
    void checkComboAvailable_shouldCheckAndSave() {
        when(comboRepository.findById(1L)).thenReturn(Optional.of(enabledCombo));
        when(comboRepository.save(any(Combo.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<ComboDTO> result = comboService.checkComboAvailable(1L);

        assertTrue(result.isPresent());
        verify(comboRepository).save(enabledCombo);
    }
}
