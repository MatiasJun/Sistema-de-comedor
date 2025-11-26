package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import ar.uba.fi.ingsoft1.canteen.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class IsAfterTimeOfferConditionTest {

    private Order order;
    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setMail("test@example.com");
    }

    @Test
    void shouldSatisfyWhenOrderTimeIsAfterConditionTime() {
        // Given: condition requires time after 14:00
        IsAfterTimeOfferCondition condition = new IsAfterTimeOfferCondition(LocalTime.of(14, 0));

        // When: order is placed at 15:30
        LocalDateTime orderDateTime = LocalDateTime.of(2025, 11, 25, 15, 30);
        order = new Order(user.getId(), orderDateTime);
        order.setUser(user);

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldSatisfyWhenOrderTimeIsJustAfterConditionTime() {
        // Given: condition requires time after 14:00
        IsAfterTimeOfferCondition condition = new IsAfterTimeOfferCondition(LocalTime.of(14, 0));

        // When: order is placed at 14:01
        LocalDateTime orderDateTime = LocalDateTime.of(2025, 11, 25, 14, 1);
        order = new Order(user.getId(), orderDateTime);
        order.setUser(user);

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenOrderTimeIsBeforeConditionTime() {
        // Given: condition requires time after 14:00
        IsAfterTimeOfferCondition condition = new IsAfterTimeOfferCondition(LocalTime.of(14, 0));

        // When: order is placed at 13:59
        LocalDateTime orderDateTime = LocalDateTime.of(2025, 11, 25, 13, 59);
        order = new Order(user.getId(), orderDateTime);
        order.setUser(user);

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenOrderTimeEqualsConditionTime() {
        // Given: condition requires time after 14:00
        IsAfterTimeOfferCondition condition = new IsAfterTimeOfferCondition(LocalTime.of(14, 0));

        // When: order is placed exactly at 14:00
        LocalDateTime orderDateTime = LocalDateTime.of(2025, 11, 25, 14, 0);
        order = new Order(user.getId(), orderDateTime);
        order.setUser(user);

        // Then: condition should not be satisfied (must be AFTER, not equal)
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldWorkWithMidnightTime() {
        // Given: condition requires time after 23:30
        IsAfterTimeOfferCondition condition = new IsAfterTimeOfferCondition(LocalTime.of(23, 30));

        // When: order is placed at 23:45
        LocalDateTime orderDateTime = LocalDateTime.of(2025, 11, 25, 23, 45);
        order = new Order(user.getId(), orderDateTime);
        order.setUser(user);

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenOrderIsEarlyMorning() {
        // Given: condition requires time after 23:30
        IsAfterTimeOfferCondition condition = new IsAfterTimeOfferCondition(LocalTime.of(23, 30));

        // When: order is placed at 00:30 (early morning)
        LocalDateTime orderDateTime = LocalDateTime.of(2025, 11, 25, 0, 30);
        order = new Order(user.getId(), orderDateTime);
        order.setUser(user);

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }
}
