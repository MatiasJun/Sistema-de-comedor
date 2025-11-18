package ar.uba.fi.ingsoft1.canteen.offers.benefits;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class FixedAmountOfferBenefitTest {

    @Test
    void shouldReturnFixedDiscount() {
        // Given: benefit of $50 discount
        FixedAmountOfferBenefit benefit = new FixedAmountOfferBenefit(50.0f);
        Order order = new Order(1L, LocalDateTime.now());

        // When: calculating discount
        Float discount = benefit.calculateDiscount(order);

        // Then: should return $50
        assertEquals(50.0f, discount);
    }

    @Test
    void shouldReturnZeroWhenAmountIsZero() {
        // Given: benefit of $0 discount
        FixedAmountOfferBenefit benefit = new FixedAmountOfferBenefit(0.0f);
        Order order = new Order(1L, LocalDateTime.now());

        // When: calculating discount
        Float discount = benefit.calculateDiscount(order);

        // Then: should return $0
        assertEquals(0.0f, discount);
    }

    @Test
    void shouldNotDependOnOrderContents() {
        // Given: benefit of $100 discount
        FixedAmountOfferBenefit benefit = new FixedAmountOfferBenefit(100.0f);

        // When: calculating discount for different orders
        Order emptyOrder = new Order(1L, LocalDateTime.now());
        Order anyOrder = new Order(2L, LocalDateTime.now());

        // Then: should return same discount
        assertEquals(100.0f, benefit.calculateDiscount(emptyOrder));
        assertEquals(100.0f, benefit.calculateDiscount(anyOrder));
    }

    @Test
    void shouldReturnAmount() {
        // Given
        FixedAmountOfferBenefit benefit = new FixedAmountOfferBenefit(75.5f);

        // Then
        assertEquals(75.5f, benefit.getAmount());
    }
}
