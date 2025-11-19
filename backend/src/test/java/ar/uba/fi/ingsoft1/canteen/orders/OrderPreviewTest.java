package ar.uba.fi.ingsoft1.canteen.orders;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import ar.uba.fi.ingsoft1.canteen.combos.ComboRepository;
import ar.uba.fi.ingsoft1.canteen.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.canteen.offers.Offer;
import ar.uba.fi.ingsoft1.canteen.offers.OfferRepository;
import ar.uba.fi.ingsoft1.canteen.offers.benefits.FixedAmountOfferBenefit;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.MinAmountOfferCondition;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import ar.uba.fi.ingsoft1.canteen.products.ProductRepository;
import ar.uba.fi.ingsoft1.canteen.user.User;
import ar.uba.fi.ingsoft1.canteen.user.UserRepository;

@ExtendWith(MockitoExtension.class)
class OrderPreviewTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ComboRepository comboRepository;

    @Mock
    private OfferRepository offerRepository;

    @InjectMocks
    private OrderService orderService;

    private User testUser;
    private Product product1;
    private Product product2;
    private Combo combo1;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setMail("test@example.com");

        product1 = spy(new Product());
        product1.setId(1L);
        product1.setName("Test Product 1");
        product1.setPrice(100.0f);
        product1.setCategory("Comida");
        lenient().when(product1.getAvailableStock()).thenReturn(100);
        lenient().doNothing().when(product1).useIngredients(anyInt());

        product2 = spy(new Product());
        product2.setId(2L);
        product2.setName("Test Product 2");
        product2.setPrice(200.0f);
        product2.setCategory("Bebida");
        lenient().when(product2.getAvailableStock()).thenReturn(100);
        lenient().doNothing().when(product2).useIngredients(anyInt());

        combo1 = spy(new Combo());
        combo1.setId(1L);
        combo1.setPrice(300.0f);
        lenient().doNothing().when(combo1).useProducts();

        // Mock security context
        JwtUserDetails userDetails = new JwtUserDetails("test@example.com", "ROLE_USER");
        Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, List.of());
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByMail("test@example.com")).thenReturn(Optional.of(testUser));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
    }

    @Test
    void shouldPreviewOrderWithoutSaving() {
        // Given
        OrderCreateDTO createDTO = new OrderCreateDTO(
                Set.of(new ProductQuantityDTO(1L, 2)),
                null);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(offerRepository.findByAvailableTrue()).thenReturn(List.of());

        // When
        OrderDTO result = orderService.previewOrder(createDTO);

        // Then
        assertNotNull(result);
        assertEquals(1, result.items().size()); // 1 item with quantity 2
        assertEquals(200.0, result.subtotal(), 0.01); // 2 × $100
        assertEquals(200.0, result.total(), 0.01); // No discounts
        assertEquals(0, result.offers().size());

        // Verify order was NOT saved
        verify(orderRepository, never()).save(any(Order.class));

        // Verify stock was NOT deducted
        verify(product1, never()).useIngredients(anyInt());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldPreviewOrderWithAppliedOffers() {
        // Given: offer with $50 discount on orders over $150
        Offer offer = new Offer(
                "Test Offer",
                "Fixed $50 off",
                List.of(new MinAmountOfferCondition(150.0)),
                List.of(new FixedAmountOfferBenefit(50.0f)),
                true);
        offer.setId(1L);

        OrderCreateDTO createDTO = new OrderCreateDTO(
                Set.of(new ProductQuantityDTO(1L, 2)), // 2 × $100 = $200
                null);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(offerRepository.findByAvailableTrue()).thenReturn(List.of(offer));

        // When
        OrderDTO result = orderService.previewOrder(createDTO);

        // Then
        assertNotNull(result);
        assertEquals(1, result.offers().size());
        assertEquals("Test Offer", result.offers().get(0).name());
        assertEquals(50.0, result.offers().get(0).discount(), 0.01); // $50 discount
        assertEquals(1, result.items().size()); // 1 item with quantity 2
        assertEquals(200.0, result.subtotal(), 0.01); // 2 × $100
        assertEquals(150.0, result.total(), 0.01); // $200 - $50

        // Verify order was NOT saved
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldPreviewOrderWithMultipleProducts() {
        // Given
        OrderCreateDTO createDTO = new OrderCreateDTO(
                Set.of(
                        new ProductQuantityDTO(1L, 1), // $100
                        new ProductQuantityDTO(2L, 2) // 2 × $200 = $400
                ),
                null);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(productRepository.findById(2L)).thenReturn(Optional.of(product2));
        when(offerRepository.findByAvailableTrue()).thenReturn(List.of());

        // When
        OrderDTO result = orderService.previewOrder(createDTO);

        // Then
        assertNotNull(result);
        assertEquals(2, result.items().size());
        assertEquals(0, result.offers().size());
        assertEquals(500.0, result.subtotal(), 0.01); // $100 + $400
        assertEquals(500.0, result.total(), 0.01); // No discounts

        // Verify no database interactions
        verify(orderRepository, never()).save(any(Order.class));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldPreviewOrderWithCombo() {
        // Given
        OrderCreateDTO createDTO = new OrderCreateDTO(
                Set.of(new ProductQuantityDTO(1L, 1)),
                Set.of(new ComboQuantityDTO(1L, 1)));

        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(comboRepository.findById(1L)).thenReturn(Optional.of(combo1));
        when(offerRepository.findByAvailableTrue()).thenReturn(List.of());

        // When
        OrderDTO result = orderService.previewOrder(createDTO);

        // Then
        assertNotNull(result);
        assertEquals(1, result.items().size());
        assertEquals(1, result.combos().size());
        assertEquals(400.0, result.subtotal(), 0.01); // $100 + $300
        assertEquals(400.0, result.total(), 0.01); // No discounts

        // Verify combo stock was NOT deducted
        verify(combo1, never()).useProducts();
        verify(comboRepository, never()).save(any(Combo.class));
    }

    @Test
    void shouldPreviewOrderWithMultipleOffers() {
        // Given: two offers that both apply
        Offer offer1 = new Offer(
                "Offer 1",
                "Fixed discount",
                List.of(),
                List.of(new FixedAmountOfferBenefit(20.0f)),
                true);
        offer1.setId(1L);

        Offer offer2 = new Offer(
                "Offer 2",
                "Another discount",
                List.of(),
                List.of(new FixedAmountOfferBenefit(30.0f)),
                true);
        offer2.setId(2L);

        OrderCreateDTO createDTO = new OrderCreateDTO(
                Set.of(new ProductQuantityDTO(1L, 2)),
                null);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(offerRepository.findByAvailableTrue()).thenReturn(List.of(offer1, offer2));

        // When
        OrderDTO result = orderService.previewOrder(createDTO);

        // Then
        assertNotNull(result);
        assertEquals(2, result.offers().size());
        assertEquals(1, result.items().size()); // 1 item with quantity 2
        assertEquals(200.0, result.subtotal(), 0.01); // 2 × $100

        // Verify both discounts are applied
        Double totalDiscount = result.offers().stream()
                .mapToDouble(OrderOfferDTO::discount)
                .sum();
        assertEquals(50.0, totalDiscount, 0.01); // $20 + $30
        assertEquals(150.0, result.total(), 0.01); // $200 - $50

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldPreviewEmptyOrder() {
        // Given
        OrderCreateDTO createDTO = new OrderCreateDTO(Set.of(), null);

        when(offerRepository.findByAvailableTrue()).thenReturn(List.of());

        // When
        OrderDTO result = orderService.previewOrder(createDTO);

        // Then
        assertNotNull(result);
        assertTrue(result.items().isEmpty());
        assertTrue(result.offers().isEmpty());
        assertEquals(0.0, result.subtotal(), 0.01);
        assertEquals(0.0, result.total(), 0.01);

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        // Given
        OrderCreateDTO createDTO = new OrderCreateDTO(
                Set.of(new ProductQuantityDTO(1L, 1)),
                null);

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(InsufficientStockException.class, () -> {
            orderService.previewOrder(createDTO);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() {
        // Given
        OrderCreateDTO createDTO = new OrderCreateDTO(
                Set.of(new ProductQuantityDTO(999L, 1)),
                null);

        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.previewOrder(createDTO);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldCalculateSameResultAsCreateOrder() {
        // Given: same order data
        OrderCreateDTO createDTO = new OrderCreateDTO(
                Set.of(new ProductQuantityDTO(1L, 3)),
                null);

        Offer offer = new Offer(
                "Test Offer",
                "Fixed discount",
                List.of(),
                List.of(new FixedAmountOfferBenefit(25.0f)),
                true);
        offer.setId(1L);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(offerRepository.findByAvailableTrue()).thenReturn(List.of(offer));

        // Mock for createOrder
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setId(100L);
            return savedOrder;
        });

        // When
        OrderDTO previewResult = orderService.previewOrder(createDTO);
        OrderDTO createResult = orderService.createOrder(createDTO);

        // Then: preview and actual order should have same calculations
        assertEquals(previewResult.items().size(), createResult.items().size());
        assertEquals(previewResult.offers().size(), createResult.offers().size());
        assertEquals(previewResult.subtotal(), createResult.subtotal(), 0.01);
        assertEquals(previewResult.total(), createResult.total(), 0.01);

        // Verify discount amounts match
        if (!previewResult.offers().isEmpty()) {
            assertEquals(previewResult.offers().get(0).discount(),
                    createResult.offers().get(0).discount(), 0.01);
        }

        // But preview should NOT have an ID (will be 0 as not saved)
        assertEquals(0L, previewResult.id());

        // And create should have saved the order with generated ID
        assertEquals(100L, createResult.id());
        verify(orderRepository, times(1)).save(any(Order.class));
    }
}
