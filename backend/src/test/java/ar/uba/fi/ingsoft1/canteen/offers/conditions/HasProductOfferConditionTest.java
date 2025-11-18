package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import ar.uba.fi.ingsoft1.canteen.orders.OrderItem;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HasProductOfferConditionTest {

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
        product2.setPrice(200.0f);
    }

    @Test
    void shouldSatisfyWhenOrderHasExactMinimumQuantity() {
        // Given: condition requires 2 units of product ID 1
        HasProductOfferCondition condition = new HasProductOfferCondition(1L, 2);

        // When: order has exactly 2 units of product 1
        order.setItems(List.of(
                new OrderItem(order, product1, 2)));

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldSatisfyWhenOrderExceedsMinimumQuantity() {
        // Given: condition requires 1 unit of product ID 1
        HasProductOfferCondition condition = new HasProductOfferCondition(1L, 1);

        // When: order has 5 units of product 1
        order.setItems(List.of(
                new OrderItem(order, product1, 5)));

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenQuantityBelowMinimum() {
        // Given: condition requires 3 units of product ID 1
        HasProductOfferCondition condition = new HasProductOfferCondition(1L, 3);

        // When: order has only 2 units of product 1
        order.setItems(List.of(
                new OrderItem(order, product1, 2)));

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenProductNotInOrder() {
        // Given: condition requires 1 unit of product ID 1
        HasProductOfferCondition condition = new HasProductOfferCondition(1L, 1);

        // When: order has only product 2
        order.setItems(List.of(
                new OrderItem(order, product2, 3)));

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenOrderIsEmpty() {
        // Given: condition requires 1 unit of product ID 1
        HasProductOfferCondition condition = new HasProductOfferCondition(1L, 1);

        // When: order is empty
        order.setItems(List.of());

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldIgnoreOtherProductsInOrder() {
        // Given: condition requires 2 units of product ID 1
        HasProductOfferCondition condition = new HasProductOfferCondition(1L, 2);

        // When: order has 1 unit of product 1 and 10 units of product 2
        order.setItems(List.of(
                new OrderItem(order, product1, 1),
                new OrderItem(order, product2, 10)));

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldReturnProductIdAndMinQuantity() {
        // Given
        HasProductOfferCondition condition = new HasProductOfferCondition(42L, 5);

        // Then
        assertEquals(42L, condition.getProductId());
        assertEquals(5, condition.getMinQuantity());
    }
}
