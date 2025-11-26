package ar.uba.fi.ingsoft1.canteen.offers.benefits;

import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import ar.uba.fi.ingsoft1.canteen.orders.Order;
import ar.uba.fi.ingsoft1.canteen.orders.OrderComboItem;
import ar.uba.fi.ingsoft1.canteen.orders.OrderItem;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FullOrderPercentageDiscountOfferBenefitTest {

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order(1L, LocalDateTime.now());
    }

    @Test
    void shouldCalculateDiscountOnFullOrderWithProducts() {
        // Given: 10% discount on full order
        FullOrderPercentageDiscountOfferBenefit benefit = new FullOrderPercentageDiscountOfferBenefit(10);

        // When: order has products totaling $1000
        Product product1 = createProduct(1L, "Comida", 400.0f);
        Product product2 = createProduct(2L, "Bebida", 300.0f);

        order.setItems(List.of(
                new OrderItem(order, product1, 1), // $400
                new OrderItem(order, product2, 2) // $600
        ));

        // Then: discount should be $100 (10% of $1000)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(100.0f, discount, 0.01f);
    }

    @Test
    void shouldCalculateDiscountOnFullOrderWithProductsAndCombos() {
        // Given: 15% discount on full order
        FullOrderPercentageDiscountOfferBenefit benefit = new FullOrderPercentageDiscountOfferBenefit(15);

        // When: order has products and combos
        Product product = createProduct(1L, "Comida", 500.0f);
        Combo combo = createCombo(1L, 300.0f);

        order.setItems(List.of(new OrderItem(order, product, 2))); // $1000
        order.setComboItems(List.of(new OrderComboItem(order, combo, 1))); // $300

        // Then: discount should be $195 (15% of $1300)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(195.0f, discount, 0.01f);
    }

    @Test
    void shouldCalculate20PercentDiscount() {
        // Given: 20% discount on full order
        FullOrderPercentageDiscountOfferBenefit benefit = new FullOrderPercentageDiscountOfferBenefit(20);

        // When: order subtotal is $500
        Product product = createProduct(1L, "Comida", 100.0f);
        order.setItems(List.of(new OrderItem(order, product, 5)));

        // Then: discount should be $100 (20% of $500)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(100.0f, discount, 0.01f);
    }

    @Test
    void shouldCalculate50PercentDiscount() {
        // Given: 50% discount on full order
        FullOrderPercentageDiscountOfferBenefit benefit = new FullOrderPercentageDiscountOfferBenefit(50);

        // When: order subtotal is $800
        Product product1 = createProduct(1L, "Comida", 200.0f);
        Product product2 = createProduct(2L, "Bebida", 150.0f);

        order.setItems(List.of(
                new OrderItem(order, product1, 3), // $600
                new OrderItem(order, product2, 1) // $150
        ));

        // Then: discount should be $375 (50% of $750)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(375.0f, discount, 0.01f);
    }

    @Test
    void shouldCalculate100PercentDiscount() {
        // Given: 100% discount (free order)
        FullOrderPercentageDiscountOfferBenefit benefit = new FullOrderPercentageDiscountOfferBenefit(100);

        // When: order subtotal is $250
        Product product = createProduct(1L, "Comida", 250.0f);
        order.setItems(List.of(new OrderItem(order, product, 1)));

        // Then: discount should be $250 (100% of $250)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(250.0f, discount, 0.01f);
    }

    @Test
    void shouldReturnZeroForEmptyOrder() {
        // Given: 10% discount on full order
        FullOrderPercentageDiscountOfferBenefit benefit = new FullOrderPercentageDiscountOfferBenefit(10);

        // When: order is empty
        order.setItems(List.of());

        // Then: discount should be $0
        Float discount = benefit.calculateDiscount(order);
        assertEquals(0.0f, discount, 0.01f);
    }

    @Test
    void shouldCalculateDiscountWithDecimalPercentages() {
        // Given: 12.5% discount on full order (testing with non-integer percentage)
        FullOrderPercentageDiscountOfferBenefit benefit = new FullOrderPercentageDiscountOfferBenefit(12);

        // When: order subtotal is $1000
        Product product = createProduct(1L, "Comida", 1000.0f);
        order.setItems(List.of(new OrderItem(order, product, 1)));

        // Then: discount should be $120 (12% of $1000)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(120.0f, discount, 0.01f);
    }

    @Test
    void shouldApplyDiscountToEntireOrder() {
        // Given: 5% discount on full order
        FullOrderPercentageDiscountOfferBenefit benefit = new FullOrderPercentageDiscountOfferBenefit(5);

        // When: order has mixed items from different categories
        Product comida = createProduct(1L, "Comida", 300.0f);
        Product bebida = createProduct(2L, "Bebida", 100.0f);
        Product postre = createProduct(3L, "Postre", 200.0f);

        order.setItems(List.of(
                new OrderItem(order, comida, 1), // $300
                new OrderItem(order, bebida, 3), // $300
                new OrderItem(order, postre, 1) // $200
        ));

        // Then: discount should be $40 (5% of $800)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(40.0f, discount, 0.01f);
    }

    @Test
    void shouldReturnPercentage() {
        // Given
        FullOrderPercentageDiscountOfferBenefit benefit = new FullOrderPercentageDiscountOfferBenefit(25);

        // Then
        assertEquals(25, benefit.getPercentage());
    }

    private Product createProduct(Long id, String category, Float price) {
        Product product = new Product();
        product.setId(id);
        product.setCategory(category);
        product.setPrice(price);
        return product;
    }

    private Combo createCombo(Long id, Float price) {
        Combo combo = new Combo();
        combo.setId(id);
        combo.setPrice(price);
        return combo;
    }
}
