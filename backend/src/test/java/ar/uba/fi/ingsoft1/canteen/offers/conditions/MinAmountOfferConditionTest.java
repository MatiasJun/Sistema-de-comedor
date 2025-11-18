package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import ar.uba.fi.ingsoft1.canteen.orders.OrderItem;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MinAmountOfferConditionTest {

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
    void shouldSatisfyWhenOrderTotalExceedsMinAmount() {
        // Given: condition requires minimum $250
        MinAmountOfferCondition condition = new MinAmountOfferCondition(250.0);

        // When: order has $300 worth of products
        OrderItem item1 = new OrderItem(order, product1, 1); // $100
        OrderItem item2 = new OrderItem(order, product2, 1); // $200
        order.setItems(List.of(item1, item2));

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldSatisfyWhenOrderTotalEqualsMinAmount() {
        // Given: condition requires minimum $300
        MinAmountOfferCondition condition = new MinAmountOfferCondition(300.0);

        // When: order has exactly $300
        OrderItem item1 = new OrderItem(order, product1, 1); // $100
        OrderItem item2 = new OrderItem(order, product2, 1); // $200
        order.setItems(List.of(item1, item2));

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenOrderTotalBelowMinAmount() {
        // Given: condition requires minimum $500
        MinAmountOfferCondition condition = new MinAmountOfferCondition(500.0);

        // When: order has only $300
        OrderItem item1 = new OrderItem(order, product1, 1); // $100
        OrderItem item2 = new OrderItem(order, product2, 1); // $200
        order.setItems(List.of(item1, item2));

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenOrderIsEmpty() {
        // Given: condition requires minimum $100
        MinAmountOfferCondition condition = new MinAmountOfferCondition(100.0);

        // When: order is empty
        order.setItems(List.of());

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldReturnMinAmount() {
        // Given
        MinAmountOfferCondition condition = new MinAmountOfferCondition(250.0);

        // Then
        assertEquals(250.0, condition.getMinAmount());
    }
}
