package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import ar.uba.fi.ingsoft1.canteen.orders.Order;
import ar.uba.fi.ingsoft1.canteen.orders.OrderComboItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HasComboOfferConditionTest {

    private Order order;
    private Combo combo1;
    private Combo combo2;

    @BeforeEach
    void setUp() {
        order = new Order(1L, LocalDateTime.now());

        combo1 = new Combo();
        combo1.setId(1L);
        combo1.setPrice(500.0f);

        combo2 = new Combo();
        combo2.setId(2L);
        combo2.setPrice(600.0f);
    }

    @Test
    void shouldSatisfyWhenOrderHasExactMinimumQuantity() {
        // Given: condition requires 1 combo with ID 1
        HasComboOfferCondition condition = new HasComboOfferCondition(1L, 1);

        // When: order has exactly 1 combo 1
        order.setComboItems(List.of(
                new OrderComboItem(order, combo1, 1)));

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldSatisfyWhenOrderExceedsMinimumQuantity() {
        // Given: condition requires 2 combos with ID 1
        HasComboOfferCondition condition = new HasComboOfferCondition(1L, 2);

        // When: order has 3 combos 1
        order.setComboItems(List.of(
                new OrderComboItem(order, combo1, 3)));

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenQuantityBelowMinimum() {
        // Given: condition requires 3 combos with ID 1
        HasComboOfferCondition condition = new HasComboOfferCondition(1L, 3);

        // When: order has only 2 combos 1
        order.setComboItems(List.of(
                new OrderComboItem(order, combo1, 2)));

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenComboNotInOrder() {
        // Given: condition requires 1 combo with ID 1
        HasComboOfferCondition condition = new HasComboOfferCondition(1L, 1);

        // When: order has only combo 2
        order.setComboItems(List.of(
                new OrderComboItem(order, combo2, 2)));

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenOrderHasNoCombos() {
        // Given: condition requires 1 combo with ID 1
        HasComboOfferCondition condition = new HasComboOfferCondition(1L, 1);

        // When: order has no combos
        order.setComboItems(List.of());

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldIgnoreOtherCombosInOrder() {
        // Given: condition requires 2 combos with ID 1
        HasComboOfferCondition condition = new HasComboOfferCondition(1L, 2);

        // When: order has 1 combo 1 and 10 combo 2
        order.setComboItems(List.of(
                new OrderComboItem(order, combo1, 1),
                new OrderComboItem(order, combo2, 10)));

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldReturnComboIdAndMinQuantity() {
        // Given
        HasComboOfferCondition condition = new HasComboOfferCondition(99L, 3);

        // Then
        assertEquals(99L, condition.getComboId());
        assertEquals(3, condition.getMinQuantity());
    }
}
