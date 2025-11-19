package ar.uba.fi.ingsoft1.canteen.offers.benefits;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import ar.uba.fi.ingsoft1.canteen.orders.OrderItem;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FreeProductOfferBenefitTest {

    private Order order;
    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        order = new Order(1L, LocalDateTime.now());

        product1 = new Product();
        product1.setId(1L);
        product1.setPrice(100.0f);

        product2 = new Product();
        product2.setId(2L);
        product2.setPrice(50.0f);
    }

    @Test
    void shouldCalculateDiscountForSingleFreeProduct() {
        // Given: 1 free product with ID 1
        FreeProductOfferBenefit benefit = new FreeProductOfferBenefit(1, 1L);

        // When: order contains product 1 at $100
        order.setItems(List.of(new OrderItem(order, product1, 1)));

        // Then: discount should be $100
        Float discount = benefit.calculateDiscount(order);
        assertEquals(100.0f, discount, 0.01f);
    }

    @Test
    void shouldCalculateDiscountForMultipleFreeProducts() {
        // Given: 2 free products with ID 2
        FreeProductOfferBenefit benefit = new FreeProductOfferBenefit(2, 2L);

        // When: order contains product 2 at $50
        order.setItems(List.of(new OrderItem(order, product2, 3)));

        // Then: discount should be $100 (2 × $50)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(100.0f, discount, 0.01f);
    }

    @Test
    void shouldReturnZeroWhenProductNotInOrder() {
        // Given: 1 free product with ID 1
        FreeProductOfferBenefit benefit = new FreeProductOfferBenefit(1, 1L);

        // When: order contains only product 2
        order.setItems(List.of(new OrderItem(order, product2, 1)));

        // Then: discount should be $0
        Float discount = benefit.calculateDiscount(order);
        assertEquals(0.0f, discount, 0.01f);
    }

    @Test
    void shouldReturnZeroWhenOrderIsEmpty() {
        // Given: 1 free product with ID 1
        FreeProductOfferBenefit benefit = new FreeProductOfferBenefit(1, 1L);

        // When: order is empty
        order.setItems(List.of());

        // Then: discount should be $0
        Float discount = benefit.calculateDiscount(order);
        assertEquals(0.0f, discount, 0.01f);
    }

    @Test
    void shouldCalculateDiscountBasedOnProductPrice() {
        // Given: 3 free products with ID 1
        FreeProductOfferBenefit benefit = new FreeProductOfferBenefit(3, 1L);

        // When: product 1 costs $100
        order.setItems(List.of(new OrderItem(order, product1, 5)));

        // Then: discount should be $300 (3 × $100)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(300.0f, discount, 0.01f);
    }

    @Test
    void shouldReturnProductIdAndQuantity() {
        // Given
        FreeProductOfferBenefit benefit = new FreeProductOfferBenefit(5, 42L);

        // Then
        assertEquals(42L, benefit.getProductId());
        assertEquals(5, benefit.getQuantity());
    }
}
