package ar.uba.fi.ingsoft1.canteen.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import ar.uba.fi.ingsoft1.canteen.offers.Offer;
import ar.uba.fi.ingsoft1.canteen.offers.OfferRepository;
import ar.uba.fi.ingsoft1.canteen.offers.benefits.FixedAmountOfferBenefit;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.MinAmountOfferCondition;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import ar.uba.fi.ingsoft1.canteen.products.ProductRepository;
import ar.uba.fi.ingsoft1.canteen.user.User;
import ar.uba.fi.ingsoft1.canteen.user.UserRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceOfferIntegrationTest {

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

        // Use spy to override getAvailableStock and useIngredients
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
        ar.uba.fi.ingsoft1.canteen.config.security.JwtUserDetails userDetails = new ar.uba.fi.ingsoft1.canteen.config.security.JwtUserDetails(
                "test@example.com", "ROLE_USER");
        Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, List.of());
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByMail("test@example.com")).thenReturn(Optional.of(testUser));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
    }

    @Test
    void shouldCreateOrderWithoutOffersWhenNoneAvailable() {
        // Given: no available offers
        OrderCreateDTO createDTO = new OrderCreateDTO(
                Set.of(new ProductQuantityDTO(1L, 2)),
                null);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(offerRepository.findByAvailableTrue()).thenReturn(List.of());
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setId(100L);
            return savedOrder;
        });

        // When
        OrderDTO result = orderService.createOrder(createDTO);

        // Then
        assertNotNull(result);
        verify(offerRepository).findByAvailableTrue();
    }

    @Test
    void shouldCreateOrderWithApplicableOffer() {
        // Given: offer that always applies (no conditions)
        Offer alwaysOffer = new Offer(
                "Always Special",
                "Always applies",
                List.of(),
                List.of(new FixedAmountOfferBenefit(50.0f)),
                true);
        alwaysOffer.setId(1L);

        OrderCreateDTO createDTO = new OrderCreateDTO(
                Set.of(new ProductQuantityDTO(1L, 2)),
                null);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(offerRepository.findByAvailableTrue()).thenReturn(List.of(alwaysOffer));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setId(101L);

            // Verify offer was applied
            assertEquals(1, savedOrder.getOfferItems().size());
            assertEquals(alwaysOffer, savedOrder.getOfferItems().get(0).getOffer());

            return savedOrder;
        });

        // When
        OrderDTO result = orderService.createOrder(createDTO);

        // Then
        assertNotNull(result);
        verify(offerRepository).findByAvailableTrue();
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void shouldNotApplyOfferWhenConditionsNotMet() {
        // Given: offer that requires $500 minimum
        Offer highMinOffer = new Offer(
                "High Min Amount",
                "Requires 1000 minimum",
                List.of(new MinAmountOfferCondition(1000.0)),
                List.of(new FixedAmountOfferBenefit(100.0f)),
                true);
        highMinOffer.setId(2L);

        OrderCreateDTO createDTO = new OrderCreateDTO(
                Set.of(new ProductQuantityDTO(1L, 1)), // Only $100
                null);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(offerRepository.findByAvailableTrue()).thenReturn(List.of(highMinOffer));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setId(101L);

            // Verify offer was NOT applied
            assertEquals(0, savedOrder.getOfferItems().size());

            return savedOrder;
        });

        // When
        OrderDTO result = orderService.createOrder(createDTO);

        // Then
        assertNotNull(result);
        verify(offerRepository).findByAvailableTrue();
    }

    @Test
    void shouldApplyMultipleOffersWhenAllConditionsMet() {
        // Given: two offers that both apply
        Offer offer1 = new Offer(
                "Offer 1",
                "Fixed discount",
                List.of(), // No conditions, always applies
                List.of(new FixedAmountOfferBenefit(20.0f)),
                true);
        offer1.setId(3L);

        Offer offer2 = new Offer(
                "Offer 2",
                "Another discount",
                List.of(), // No conditions, always applies
                List.of(new FixedAmountOfferBenefit(30.0f)),
                true);
        offer2.setId(4L);

        OrderCreateDTO createDTO = new OrderCreateDTO(
                Set.of(new ProductQuantityDTO(1L, 2)),
                null);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(offerRepository.findByAvailableTrue()).thenReturn(List.of(offer1, offer2));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setId(102L);

            // Verify both offers were applied
            assertEquals(2, savedOrder.getOfferItems().size());

            return savedOrder;
        });

        // When
        OrderDTO result = orderService.createOrder(createDTO);

        // Then
        assertNotNull(result);
        verify(offerRepository).findByAvailableTrue();
    }

    @Test
    void shouldCalculateCorrectTotalWithOfferDiscount() {
        // Given: offer with $50 discount
        Offer offer = new Offer(
                "Test Offer",
                "Fixed $50 off",
                List.of(),
                List.of(new FixedAmountOfferBenefit(50.0f)),
                true);
        offer.setId(5L);

        OrderCreateDTO createDTO = new OrderCreateDTO(
                Set.of(new ProductQuantityDTO(1L, 2)), // 2 × $100 = $200
                null);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(offerRepository.findByAvailableTrue()).thenReturn(List.of(offer));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setId(103L);

            // Verify total is correct: $200 - $50 = $150
            assertEquals(200.0, savedOrder.getSubtotal(), 0.01);
            assertEquals(150.0, savedOrder.getTotalAmount(), 0.01);

            return savedOrder;
        });

        // When
        OrderDTO result = orderService.createOrder(createDTO);

        // Then
        assertNotNull(result);
    }

    @Test
    void shouldNotApplyUnavailableOffers() {
        // Given: offer that is not available (repository returns empty for available
        // offers)
        OrderCreateDTO createDTO = new OrderCreateDTO(
                Set.of(new ProductQuantityDTO(1L, 1)),
                null);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(offerRepository.findByAvailableTrue()).thenReturn(List.of()); // Returns empty
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setId(104L);

            // Verify no offers were applied
            assertEquals(0, savedOrder.getOfferItems().size());

            return savedOrder;
        });

        // When
        OrderDTO result = orderService.createOrder(createDTO);

        // Then
        assertNotNull(result);
        verify(offerRepository).findByAvailableTrue();
    }

    @Test
    void shouldApplyOffersWithProductsAndCombos() {
        // Given: offer that applies to any order
        Offer universalOffer = new Offer(
                "Universal Discount",
                "Always applies",
                List.of(new MinAmountOfferCondition(100.0)),
                List.of(new FixedAmountOfferBenefit(50.0f)),
                true);
        universalOffer.setId(6L);

        OrderCreateDTO createDTO = new OrderCreateDTO(
                Set.of(new ProductQuantityDTO(1L, 1)),
                Set.of(new ComboQuantityDTO(1L, 1)));

        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(comboRepository.findById(1L)).thenReturn(Optional.of(combo1));
        when(offerRepository.findByAvailableTrue()).thenReturn(List.of(universalOffer));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setId(105L);

            // Verify offer was applied even with combos
            assertEquals(1, savedOrder.getOfferItems().size());

            // Verify total: ($100 + $300) - $50 = $350
            assertEquals(400.0, savedOrder.getSubtotal(), 0.01);
            assertEquals(350.0, savedOrder.getTotalAmount(), 0.01);

            return savedOrder;
        });

        // When
        OrderDTO result = orderService.createOrder(createDTO);

        // Then
        assertNotNull(result);
    }
}
