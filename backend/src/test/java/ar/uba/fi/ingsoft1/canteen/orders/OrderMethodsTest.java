package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class OrderMethodsTest {

    private Order order;
    private Product product1;
    private Product product2;
    private Product product3;
    private Combo combo1;
    private Combo combo2;

    @BeforeEach
    void setUp() {
        order = new Order(1L, LocalDateTime.now());

        product1 = new Product();
        product1.setId(1L);
        product1.setCategory("Comida");
        product1.setPrice(100.0f);

        product2 = new Product();
        product2.setId(2L);
        product2.setCategory("Comida");
        product2.setPrice(150.0f);

        product3 = new Product();
        product3.setId(3L);
        product3.setCategory("Bebida");
        product3.setPrice(50.0f);

        combo1 = new Combo();
        combo1.setId(1L);
        combo1.setPrice(300.0f);

        combo2 = new Combo();
        combo2.setId(2L);
        combo2.setPrice(400.0f);
    }

    // ========== findProductItem(Long productId) Tests ==========

    @Test
    void shouldFindProductItemById() {
        // Given
        order.setItems(List.of(
                new OrderItem(order, product1, 2),
                new OrderItem(order, product2, 1)));

        // When
        Optional<OrderItem> result = order.findProductItem(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(product1, result.get().getProduct());
        assertEquals(2, result.get().getQuantity());
    }

    @Test
    void shouldReturnEmptyWhenProductNotFound() {
        // Given
        order.setItems(List.of(
                new OrderItem(order, product1, 1)));

        // When
        Optional<OrderItem> result = order.findProductItem(999L);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void shouldReturnEmptyWhenOrderHasNoItems() {
        // Given
        order.setItems(List.of());

        // When
        Optional<OrderItem> result = order.findProductItem(1L);

        // Then
        assertFalse(result.isPresent());
    }

    // ========== findProductItem(String productCategory) Tests ==========

    @Test
    void shouldFindAllProductsInCategory() {
        // Given
        order.setItems(List.of(
                new OrderItem(order, product1, 2), // Comida
                new OrderItem(order, product2, 1), // Comida
                new OrderItem(order, product3, 3) // Bebida
        ));

        // When
        List<OrderItem> result = order.findProductItem("Comida");

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(item -> item.getProduct().getId().equals(1L)));
        assertTrue(result.stream().anyMatch(item -> item.getProduct().getId().equals(2L)));
    }

    @Test
    void shouldReturnEmptyListWhenCategoryNotFound() {
        // Given
        order.setItems(List.of(
                new OrderItem(order, product1, 1) // Comida
        ));

        // When
        List<OrderItem> result = order.findProductItem("Postre");

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenNoItemsInOrder() {
        // Given
        order.setItems(List.of());

        // When
        List<OrderItem> result = order.findProductItem("Comida");

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindSingleProductInCategory() {
        // Given
        order.setItems(List.of(
                new OrderItem(order, product3, 5) // Bebida
        ));

        // When
        List<OrderItem> result = order.findProductItem("Bebida");

        // Then
        assertEquals(1, result.size());
        assertEquals(5, result.get(0).getQuantity());
    }

    // ========== findComboItem(Long comboId) Tests ==========

    @Test
    void shouldFindComboItemById() {
        // Given
        order.setComboItems(List.of(
                new OrderComboItem(order, combo1, 1),
                new OrderComboItem(order, combo2, 2)));

        // When
        Optional<OrderComboItem> result = order.findComboItem(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(combo1, result.get().getCombo());
        assertEquals(1, result.get().getQuantity());
    }

    @Test
    void shouldReturnEmptyWhenComboNotFound() {
        // Given
        order.setComboItems(List.of(
                new OrderComboItem(order, combo1, 1)));

        // When
        Optional<OrderComboItem> result = order.findComboItem(999L);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void shouldReturnEmptyWhenOrderHasNoCombos() {
        // Given
        order.setComboItems(List.of());

        // When
        Optional<OrderComboItem> result = order.findComboItem(1L);

        // Then
        assertFalse(result.isPresent());
    }

    // ========== getSubtotal() Tests ==========

    @Test
    void shouldCalculateSubtotalWithProductsOnly() {
        // Given
        order.setItems(List.of(
                new OrderItem(order, product1, 2), // 2 × $100 = $200
                new OrderItem(order, product2, 1) // 1 × $150 = $150
        ));
        order.setComboItems(List.of());

        // When
        Double subtotal = order.getSubtotal();

        // Then
        assertEquals(350.0, subtotal, 0.01);
    }

    @Test
    void shouldCalculateSubtotalWithCombosOnly() {
        // Given
        order.setItems(List.of());
        order.setComboItems(List.of(
                new OrderComboItem(order, combo1, 1), // 1 × $300 = $300
                new OrderComboItem(order, combo2, 1) // 1 × $400 = $400
        ));

        // When
        Double subtotal = order.getSubtotal();

        // Then
        assertEquals(700.0, subtotal, 0.01);
    }

    @Test
    void shouldCalculateSubtotalWithProductsAndCombos() {
        // Given
        order.setItems(List.of(
                new OrderItem(order, product1, 1) // $100
        ));
        order.setComboItems(List.of(
                new OrderComboItem(order, combo1, 1) // $300
        ));

        // When
        Double subtotal = order.getSubtotal();

        // Then
        assertEquals(400.0, subtotal, 0.01);
    }

    @Test
    void shouldReturnZeroSubtotalForEmptyOrder() {
        // Given
        order.setItems(List.of());
        order.setComboItems(List.of());

        // When
        Double subtotal = order.getSubtotal();

        // Then
        assertEquals(0.0, subtotal, 0.01);
    }

    // ========== getTotalAmount() Tests ==========

    @Test
    void shouldCalculateTotalWithoutOffers() {
        // Given
        order.setItems(List.of(
                new OrderItem(order, product1, 2) // $200
        ));
        order.setOfferItems(List.of());

        // When
        Double total = order.getTotalAmount();

        // Then
        assertEquals(200.0, total, 0.01);
    }

    @Test
    void shouldCalculateTotalWithOfferDiscount() {
        // Given: order with $200 subtotal
        order.setItems(List.of(
                new OrderItem(order, product1, 2) // $200
        ));

        // Create mock offer that applies $50 discount
        ar.uba.fi.ingsoft1.canteen.offers.Offer mockOffer = new ar.uba.fi.ingsoft1.canteen.offers.Offer(
                "Test Offer",
                "Test",
                List.of(),
                List.of(new ar.uba.fi.ingsoft1.canteen.offers.benefits.FixedAmountOfferBenefit(50.0f)),
                true);

        order.setOfferItems(List.of(
                new OrderOfferItem(order, mockOffer)));

        // When
        Double total = order.getTotalAmount();

        // Then: $200 - $50 = $150
        assertEquals(150.0, total, 0.01);
    }

    @Test
    void shouldCalculateTotalWithMultipleOffers() {
        // Given: order with $300 subtotal
        order.setItems(List.of(
                new OrderItem(order, product1, 3) // $300
        ));

        // Create two offers with $20 and $30 discounts
        ar.uba.fi.ingsoft1.canteen.offers.Offer offer1 = new ar.uba.fi.ingsoft1.canteen.offers.Offer(
                "Offer 1", "Test", List.of(),
                List.of(new ar.uba.fi.ingsoft1.canteen.offers.benefits.FixedAmountOfferBenefit(20.0f)),
                true);

        ar.uba.fi.ingsoft1.canteen.offers.Offer offer2 = new ar.uba.fi.ingsoft1.canteen.offers.Offer(
                "Offer 2", "Test", List.of(),
                List.of(new ar.uba.fi.ingsoft1.canteen.offers.benefits.FixedAmountOfferBenefit(30.0f)),
                true);

        order.setOfferItems(List.of(
                new OrderOfferItem(order, offer1),
                new OrderOfferItem(order, offer2)));

        // When
        Double total = order.getTotalAmount();

        // Then: $300 - $20 - $30 = $250
        assertEquals(250.0, total, 0.01);
    }

    @Test
    void shouldRoundTotalToTwoDecimals() {
        // Given: products that create decimal total
        Product decimalProduct = new Product();
        decimalProduct.setId(99L);
        decimalProduct.setPrice(33.33f);

        order.setItems(List.of(
                new OrderItem(order, decimalProduct, 3) // 3 × $33.33 = $99.99
        ));
        order.setOfferItems(List.of());

        // When
        Double total = order.getTotalAmount();

        // Then
        assertEquals(99.99, total, 0.01);
    }
}
