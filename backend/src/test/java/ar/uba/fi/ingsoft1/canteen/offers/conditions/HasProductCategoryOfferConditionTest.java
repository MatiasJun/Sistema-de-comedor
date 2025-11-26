package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import ar.uba.fi.ingsoft1.canteen.orders.OrderItem;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HasProductCategoryOfferConditionTest {

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order(1L, LocalDateTime.now());
    }

    @Test
    void shouldSatisfyWhenOrderHasMinimumQuantityOfCategory() {
        // Given: condition requires 2 items from "Comida" category (same product)
        HasProductCategoryOfferCondition condition = new HasProductCategoryOfferCondition("Comida", 2);

        // When: order has 2 of the same "Comida" product
        Product product1 = createProduct(1L, "Comida", 100.0f);

        order.setItems(List.of(
                new OrderItem(order, product1, 2)));

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldSatisfyWhenOrderExceedsMinimumQuantity() {
        // Given: condition requires 2 items from "Kiosco" category
        HasProductCategoryOfferCondition condition = new HasProductCategoryOfferCondition("Kiosco", 2);

        // When: order has 3 "Kiosco" items
        Product product1 = createProduct(1L, "Kiosco", 50.0f);

        order.setItems(List.of(
                new OrderItem(order, product1, 3)));

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldSumQuantitiesFromMultipleProductsInSameCategory() {
        // Given: condition requires 5 items from "Comida" category (same product)
        HasProductCategoryOfferCondition condition = new HasProductCategoryOfferCondition("Comida", 5);

        // When: order has 6 of the same "Comida" product
        Product product1 = createProduct(1L, "Comida", 100.0f);

        order.setItems(List.of(
                new OrderItem(order, product1, 6)));

        // Then: condition should be satisfied (6 >= 5)
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenQuantityBelowMinimum() {
        // Given: condition requires 3 items from "Bebida" category
        HasProductCategoryOfferCondition condition = new HasProductCategoryOfferCondition("Bebida", 3);

        // When: order has only 2 "Bebida" items
        Product product1 = createProduct(1L, "Bebida", 80.0f);

        order.setItems(List.of(
                new OrderItem(order, product1, 2)));

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenCategoryNotInOrder() {
        // Given: condition requires 1 item from "Postre" category
        HasProductCategoryOfferCondition condition = new HasProductCategoryOfferCondition("Postre", 1);

        // When: order has no "Postre" items
        Product product1 = createProduct(1L, "Comida", 100.0f);

        order.setItems(List.of(
                new OrderItem(order, product1, 2)));

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotCountOtherCategories() {
        // Given: condition requires 3 items from "Comida" category
        HasProductCategoryOfferCondition condition = new HasProductCategoryOfferCondition("Comida", 3);

        // When: order has 2 "Comida" and 5 "Kiosco" items
        Product comida = createProduct(1L, "Comida", 100.0f);
        Product kiosco = createProduct(2L, "Kiosco", 50.0f);

        order.setItems(List.of(
                new OrderItem(order, comida, 2),
                new OrderItem(order, kiosco, 5)));

        // Then: condition should not be satisfied (only counts 2 "Comida")
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldReturnProductCategoryAndMinQuantity() {
        // Given
        HasProductCategoryOfferCondition condition = new HasProductCategoryOfferCondition("Comida", 3);

        // Then
        assertEquals("Comida", condition.getProductCategory());
        assertEquals(3, condition.getMinQuantity());
    }

    @Test
    void shouldNotSatisfyWhenDifferentProductsInCategoryDontMeetMinimum() {
        // Given: condition requires 3 items from "Comida" category (same product)
        HasProductCategoryOfferCondition condition = new HasProductCategoryOfferCondition("Comida", 3);

        // When: order has 3 different "Comida" products, 1 of each (no single product
        // meets minimum)
        Product product1 = createProduct(1L, "Comida", 100.0f);
        Product product2 = createProduct(2L, "Comida", 150.0f);
        Product product3 = createProduct(3L, "Comida", 200.0f);

        order.setItems(List.of(
                new OrderItem(order, product1, 1),
                new OrderItem(order, product2, 1),
                new OrderItem(order, product3, 1)));

        // Then: condition should NOT be satisfied (no single product has 3+ items)
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldSatisfyWhenOneProductMeetsMinimumEvenIfOthersDont() {
        // Given: condition requires 3 items from "pizza" category (same product)
        HasProductCategoryOfferCondition condition = new HasProductCategoryOfferCondition("pizza", 3);

        // When: order has 4 cheese pizzas and 1 onion pizza
        Product cheesePizza = createProduct(1L, "pizza", 5000.0f);
        Product onionPizza = createProduct(2L, "pizza", 6000.0f);

        order.setItems(List.of(
                new OrderItem(order, cheesePizza, 4), // Meets minimum
                new OrderItem(order, onionPizza, 1) // Doesn't meet minimum
        ));

        // Then: condition should be satisfied (cheese pizza has 4 >= 3)
        assertTrue(condition.isSatisfiedBy(order));
    }

    private Product createProduct(Long id, String category, Float price) {
        Product product = new Product();
        product.setId(id);
        product.setCategory(category);
        product.setPrice(price);
        return product;
    }
}
