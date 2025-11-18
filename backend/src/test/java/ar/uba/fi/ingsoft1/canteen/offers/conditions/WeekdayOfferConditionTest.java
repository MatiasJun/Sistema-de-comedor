package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WeekdayOfferConditionTest {

    @Test
    void shouldSatisfyWhenOrderIsOnValidWeekday() {
        // Given: condition for Monday and Friday
        WeekdayOfferCondition condition = new WeekdayOfferCondition(
                Arrays.asList(DayOfWeek.MONDAY, DayOfWeek.FRIDAY));

        // When: order placed on Monday
        LocalDateTime monday = LocalDateTime.of(2024, 1, 1, 12, 0); // Jan 1, 2024 is Monday
        Order order = new Order(1L, monday);

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenOrderIsOnInvalidWeekday() {
        // Given: condition for Monday and Friday
        WeekdayOfferCondition condition = new WeekdayOfferCondition(
                Arrays.asList(DayOfWeek.MONDAY, DayOfWeek.FRIDAY));

        // When: order placed on Wednesday
        LocalDateTime wednesday = LocalDateTime.of(2024, 1, 3, 12, 0);
        Order order = new Order(1L, wednesday);

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldSatisfyWhenWeekdayListContainsSingleDay() {
        // Given: condition for Saturday only
        WeekdayOfferCondition condition = new WeekdayOfferCondition(
                List.of(DayOfWeek.SATURDAY));

        // When: order placed on Saturday
        LocalDateTime saturday = LocalDateTime.of(2024, 1, 6, 12, 0);
        Order order = new Order(1L, saturday);

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldSatisfyWhenWeekdayListContainsAllDays() {
        // Given: condition for all days of the week
        WeekdayOfferCondition condition = new WeekdayOfferCondition(
                Arrays.asList(DayOfWeek.values()));

        // When: order placed on any day
        LocalDateTime tuesday = LocalDateTime.of(2024, 1, 2, 12, 0);
        Order order = new Order(1L, tuesday);

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldReturnWeekdaysList() {
        // Given
        List<DayOfWeek> weekdays = Arrays.asList(DayOfWeek.MONDAY, DayOfWeek.FRIDAY);
        WeekdayOfferCondition condition = new WeekdayOfferCondition(weekdays);

        // Then
        assertEquals(weekdays, condition.getWeekdays());
    }
}
