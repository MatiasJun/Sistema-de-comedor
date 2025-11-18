package ar.uba.fi.ingsoft1.canteen.offers.benefits;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import ar.uba.fi.ingsoft1.canteen.orders.OrderItem;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductCategoryPercentageDiscountOfferBenefitTest {

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order(1L, LocalDateTime.now());
    }

    @Test
    void shouldCalculateDiscountForSingleProduct() {
        // Given: 20% discount on "Comida" category
        ProductCategoryPercentageDiscountOfferBenefit benefit = new ProductCategoryPercentageDiscountOfferBenefit(
                "Comida", 20);

        // When: order has 1 "Comida" item at $100
        Product product = createProduct(1L, "Comida", 100.0f);
        order.setItems(List.of(new OrderItem(order, product, 1)));

        // Then: discount should be $20 (20% of $100)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(20.0f, discount, 0.01f);
    }

    @Test
    void shouldCalculateDiscountForMultipleQuantities() {
        // Given: 10% discount on "Bebida" category
        ProductCategoryPercentageDiscountOfferBenefit benefit = new ProductCategoryPercentageDiscountOfferBenefit(
                "Bebida", 10);

        // When: order has 3 "Bebida" items at $50 each
        Product product = createProduct(1L, "Bebida", 50.0f);
        order.setItems(List.of(new OrderItem(order, product, 3)));

        // Then: discount should be $15 (10% of $150)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(15.0f, discount, 0.01f);
    }

    @Test
    void shouldSumDiscountsForMultipleProductsInCategory() {
        // Given: 25% discount on "Comida" category
        ProductCategoryPercentageDiscountOfferBenefit benefit = new ProductCategoryPercentageDiscountOfferBenefit(
                "Comida", 25);

        // When: order has multiple "Comida" products
        Product product1 = createProduct(1L, "Comida", 100.0f);
        Product product2 = createProduct(2L, "Comida", 200.0f);

        order.setItems(List.of(
                new OrderItem(order, product1, 2), // $200
                new OrderItem(order, product2, 1) // $200
        ));

        // Then: discount should be $100 (25% of $400)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(100.0f, discount, 0.01f);
    }

    @Test
    void shouldIgnoreOtherCategories() {
        // Given: 50% discount on "Comida" category
        ProductCategoryPercentageDiscountOfferBenefit benefit = new ProductCategoryPercentageDiscountOfferBenefit(
                "Comida", 50);

        // When: order has "Comida" and "Kiosco" products
        Product comida = createProduct(1L, "Comida", 100.0f);
        Product kiosco = createProduct(2L, "Kiosco", 200.0f);

        order.setItems(List.of(
                new OrderItem(order, comida, 1), // $100
                new OrderItem(order, kiosco, 1) // $200 (ignored)
        ));

        // Then: discount should be $50 (50% of $100 only)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(50.0f, discount, 0.01f);
    }

    @Test
    void shouldReturnZeroWhenNoCategoryMatch() {
        // Given: 20% discount on "Postre" category
        ProductCategoryPercentageDiscountOfferBenefit benefit = new ProductCategoryPercentageDiscountOfferBenefit(
                "Postre", 20);

        // When: order has no "Postre" products
        Product product = createProduct(1L, "Comida", 100.0f);
        order.setItems(List.of(new OrderItem(order, product, 1)));

        // Then: discount should be $0
        Float discount = benefit.calculateDiscount(order);
        assertEquals(0.0f, discount, 0.01f);
    }

    @Test
    void shouldHandleHundredPercentDiscount() {
        // Given: 100% discount on "Bebida" category
        ProductCategoryPercentageDiscountOfferBenefit benefit = new ProductCategoryPercentageDiscountOfferBenefit(
                "Bebida", 100);

        // When: order has "Bebida" at $75
        Product product = createProduct(1L, "Bebida", 75.0f);
        order.setItems(List.of(new OrderItem(order, product, 1)));

        // Then: discount should be $75 (100% of $75)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(75.0f, discount, 0.01f);
    }

    @Test
    void shouldReturnProductCategoryAndPercentage() {
        // Given
        ProductCategoryPercentageDiscountOfferBenefit benefit = new ProductCategoryPercentageDiscountOfferBenefit(
                "Comida", 30);

        // Then
        assertEquals("Comida", benefit.getProductCategory());
        assertEquals(30, benefit.getPercentage());
    }

    private Product createProduct(Long id, String category, Float price) {
        Product product = new Product();
        product.setId(id);
        product.setCategory(category);
        product.setPrice(price);
        return product;
    }
}
