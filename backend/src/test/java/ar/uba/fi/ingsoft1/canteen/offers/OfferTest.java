package ar.uba.fi.ingsoft1.canteen.offers;

import ar.uba.fi.ingsoft1.canteen.offers.benefits.FixedAmountOfferBenefit;
import ar.uba.fi.ingsoft1.canteen.offers.benefits.OfferBenefit;
import ar.uba.fi.ingsoft1.canteen.offers.benefits.ProductCategoryPercentageDiscountOfferBenefit;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.HasProductCategoryOfferCondition;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.MinAmountOfferCondition;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.OfferCondition;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.WeekdayOfferCondition;
import ar.uba.fi.ingsoft1.canteen.orders.Order;
import ar.uba.fi.ingsoft1.canteen.orders.OrderItem;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OfferTest {

    private Order order;
    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        // Monday order
        LocalDateTime monday = LocalDateTime.of(2024, 1, 1, 12, 0);
        order = new Order(1L, monday);

        product1 = new Product();
        product1.setId(1L);
        product1.setCategory("Comida");
        product1.setPrice(100.0f);

        product2 = new Product();
        product2.setId(2L);
        product2.setCategory("Bebida");
        product2.setPrice(50.0f);
    }

    @Test
    void shouldApplyWhenAllConditionsAreSatisfied() {
        // Given: offer with weekday and min amount conditions
        OfferCondition weekdayCondition = new WeekdayOfferCondition(List.of(DayOfWeek.MONDAY));
        OfferCondition minAmountCondition = new MinAmountOfferCondition(100.0);

        Offer offer = new Offer(
                "Monday Special",
                "Discount on Mondays over $100",
                List.of(weekdayCondition, minAmountCondition),
                List.of(new FixedAmountOfferBenefit(20.0f)),
                true);

        // When: order is on Monday with $150 total
        order.setItems(List.of(
                new OrderItem(order, product1, 1), // $100
                new OrderItem(order, product2, 1) // $50
        ));

        // Then: offer should apply
        assertTrue(offer.doesApplyToOrder(order));
    }

    @Test
    void shouldNotApplyWhenAnyConditionFails() {
        // Given: offer with weekday and min amount conditions
        OfferCondition weekdayCondition = new WeekdayOfferCondition(List.of(DayOfWeek.FRIDAY));
        OfferCondition minAmountCondition = new MinAmountOfferCondition(100.0);

        Offer offer = new Offer(
                "Friday Special",
                "Discount on Fridays over $100",
                List.of(weekdayCondition, minAmountCondition),
                List.of(new FixedAmountOfferBenefit(20.0f)),
                true);

        // When: order is on Monday (condition fails)
        order.setItems(List.of(
                new OrderItem(order, product1, 2) // $200
        ));

        // Then: offer should not apply
        assertFalse(offer.doesApplyToOrder(order));
    }

    @Test
    void shouldApplyWithNoConditions() {
        // Given: offer with no conditions (always applies)
        Offer offer = new Offer(
                "Universal Discount",
                "Always applies",
                List.of(),
                List.of(new FixedAmountOfferBenefit(10.0f)),
                true);

        // When: any order
        order.setItems(List.of(new OrderItem(order, product1, 1)));

        // Then: offer should apply
        assertTrue(offer.doesApplyToOrder(order));
    }

    @Test
    void shouldCalculateSingleBenefitDiscount() {
        // Given: offer with fixed $50 discount
        Offer offer = new Offer(
                "Fixed Discount",
                "$50 off",
                List.of(),
                List.of(new FixedAmountOfferBenefit(50.0f)),
                true);

        // When: calculating discount
        order.setItems(List.of(new OrderItem(order, product1, 1)));

        // Then: discount should be $50
        Double discount = offer.calculateDiscount(order);
        assertEquals(50.0, discount, 0.01);
    }

    @Test
    void shouldSumMultipleBenefitDiscounts() {
        // Given: offer with multiple benefits
        OfferBenefit fixedBenefit = new FixedAmountOfferBenefit(20.0f);
        OfferBenefit percentageBenefit = new ProductCategoryPercentageDiscountOfferBenefit("Comida", 10);

        Offer offer = new Offer(
                "Combo Discount",
                "$20 off + 10% off Comida",
                List.of(),
                List.of(fixedBenefit, percentageBenefit),
                true);

        // When: order has $100 Comida
        order.setItems(List.of(new OrderItem(order, product1, 1)));

        // Then: discount should be $30 ($20 fixed + $10 percentage)
        Double discount = offer.calculateDiscount(order);
        assertEquals(30.0, discount, 0.01);
    }

    @Test
    void shouldReturnZeroDiscountWithNoBenefits() {
        // Given: offer with no benefits
        Offer offer = new Offer(
                "No Benefit Offer",
                "Just conditions",
                List.of(),
                List.of(),
                true);

        // When: calculating discount
        order.setItems(List.of(new OrderItem(order, product1, 1)));

        // Then: discount should be $0
        Double discount = offer.calculateDiscount(order);
        assertEquals(0.0, discount, 0.01);
    }

    @Test
    void shouldCalculateComplexOffer() {
        // Given: "Buy 2 Comida items on Monday, get 20% off Comida"
        OfferCondition weekdayCondition = new WeekdayOfferCondition(List.of(DayOfWeek.MONDAY));
        OfferCondition hasComidaCondition = new HasProductCategoryOfferCondition("Comida", 2);
        OfferBenefit discountBenefit = new ProductCategoryPercentageDiscountOfferBenefit("Comida", 20);

        Offer offer = new Offer(
                "Monday Comida Deal",
                "20% off Comida when buying 2+ on Monday",
                List.of(weekdayCondition, hasComidaCondition),
                List.of(discountBenefit),
                true);

        // When: order has 3 Comida items on Monday
        order.setItems(List.of(
                new OrderItem(order, product1, 3) // $300
        ));

        // Then: offer should apply and discount $60 (20% of $300)
        assertTrue(offer.doesApplyToOrder(order));
        Double discount = offer.calculateDiscount(order);
        assertEquals(60.0, discount, 0.01);
    }

    @Test
    void shouldHaveCorrectFields() {
        // Given
        OfferCondition condition = new MinAmountOfferCondition(100.0);
        OfferBenefit benefit = new FixedAmountOfferBenefit(25.0f);

        // When
        Offer offer = new Offer(
                "Test Offer",
                "Test description",
                List.of(condition),
                List.of(benefit),
                true);

        // Then
        assertEquals("Test Offer", offer.getName());
        assertEquals("Test description", offer.getDescription());
        assertTrue(offer.isAvailable());
        assertEquals(1, offer.getConditions().size());
        assertEquals(1, offer.getBenefits().size());
    }

    @Test
    void shouldToggleAvailability() {
        // Given
        Offer offer = new Offer(
                "Test Offer",
                "Test description",
                List.of(),
                List.of(),
                true);

        // When
        offer.setAvailable(false);

        // Then
        assertFalse(offer.isAvailable());
    }
}
