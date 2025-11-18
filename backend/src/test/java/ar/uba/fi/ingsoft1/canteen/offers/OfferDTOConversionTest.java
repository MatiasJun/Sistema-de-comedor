package ar.uba.fi.ingsoft1.canteen.offers;

import ar.uba.fi.ingsoft1.canteen.offers.benefits.*;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.*;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OfferDTOConversionTest {

    // ========== Condition DTO Tests ==========

    @Test
    void weekdayOfferConditionDtoShouldConvertToModel() {
        // Given
        WeekdayOfferConditionDTO dto = new WeekdayOfferConditionDTO(
                List.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY));

        // When
        OfferCondition condition = dto.asOfferCondition();

        // Then
        assertInstanceOf(WeekdayOfferCondition.class, condition);
        WeekdayOfferCondition weekdayCondition = (WeekdayOfferCondition) condition;
        assertEquals(2, weekdayCondition.getWeekdays().size());
        assertTrue(weekdayCondition.getWeekdays().contains(DayOfWeek.MONDAY));
    }

    @Test
    void minAmountOfferConditionDtoShouldConvertToModel() {
        // Given
        MinAmountOfferConditionDTO dto = new MinAmountOfferConditionDTO(500.0);

        // When
        OfferCondition condition = dto.asOfferCondition();

        // Then
        assertInstanceOf(MinAmountOfferCondition.class, condition);
        MinAmountOfferCondition minAmountCondition = (MinAmountOfferCondition) condition;
        assertEquals(500.0, minAmountCondition.getMinAmount());
    }

    @Test
    void hasProductCategoryOfferConditionDtoShouldConvertToModel() {
        // Given
        HasProductCategoryOfferConditionDTO dto = new HasProductCategoryOfferConditionDTO("Comida", 3);

        // When
        OfferCondition condition = dto.asOfferCondition();

        // Then
        assertInstanceOf(HasProductCategoryOfferCondition.class, condition);
        HasProductCategoryOfferCondition categoryCondition = (HasProductCategoryOfferCondition) condition;
        assertEquals("Comida", categoryCondition.getProductCategory());
        assertEquals(3, categoryCondition.getMinQuantity());
    }

    @Test
    void hasProductOfferConditionDtoShouldConvertToModel() {
        // Given
        HasProductOfferConditionDTO dto = new HasProductOfferConditionDTO(42L, 2);

        // When
        OfferCondition condition = dto.asOfferCondition();

        // Then
        assertInstanceOf(HasProductOfferCondition.class, condition);
        HasProductOfferCondition productCondition = (HasProductOfferCondition) condition;
        assertEquals(42L, productCondition.getProductId());
        assertEquals(2, productCondition.getMinQuantity());
    }

    @Test
    void hasComboOfferConditionDtoShouldConvertToModel() {
        // Given
        HasComboOfferConditionDTO dto = new HasComboOfferConditionDTO(10L, 1);

        // When
        OfferCondition condition = dto.asOfferCondition();

        // Then
        assertInstanceOf(HasComboOfferCondition.class, condition);
        HasComboOfferCondition comboCondition = (HasComboOfferCondition) condition;
        assertEquals(10L, comboCondition.getComboId());
        assertEquals(1, comboCondition.getMinQuantity());
    }

    // ========== Benefit DTO Tests ==========

    @Test
    void fixedAmountOfferBenefitDtoShouldConvertToModel() {
        // Given
        FixedAmountOfferBenefitDTO dto = new FixedAmountOfferBenefitDTO(100.0f);

        // When
        OfferBenefit benefit = dto.asOfferBenefit();

        // Then
        assertInstanceOf(FixedAmountOfferBenefit.class, benefit);
        FixedAmountOfferBenefit fixedBenefit = (FixedAmountOfferBenefit) benefit;
        assertEquals(100.0f, fixedBenefit.getAmount());
    }

    @Test
    void productCategoryPercentageDiscountOfferBenefitDtoShouldConvertToModel() {
        // Given
        ProductCategoryPercentageDiscountOfferBenefitDTO dto = new ProductCategoryPercentageDiscountOfferBenefitDTO(
                "Bebida", 25);

        // When
        OfferBenefit benefit = dto.asOfferBenefit();

        // Then
        assertInstanceOf(ProductCategoryPercentageDiscountOfferBenefit.class, benefit);
        ProductCategoryPercentageDiscountOfferBenefit percentageBenefit = (ProductCategoryPercentageDiscountOfferBenefit) benefit;
        assertEquals("Bebida", percentageBenefit.getProductCategory());
        assertEquals(25, percentageBenefit.getPercentage());
    }

    @Test
    void freeProductOfferBenefitDtoShouldConvertToModel() {
        // Given
        FreeProductOfferBenefitDTO dto = new FreeProductOfferBenefitDTO(5L, 2);

        // When
        OfferBenefit benefit = dto.asOfferBenefit();

        // Then
        assertInstanceOf(FreeProductOfferBenefit.class, benefit);
        FreeProductOfferBenefit freeBenefit = (FreeProductOfferBenefit) benefit;
        assertEquals(5L, freeBenefit.getProductId());
        assertEquals(2, freeBenefit.getQuantity());
    }

    // ========== OfferCreateDTO Test ==========

    @Test
    void offerCreateDtoShouldConvertToOffer() {
        // Given
        List<OfferConditionDTO> conditions = List.of(
                new MinAmountOfferConditionDTO(200.0),
                new WeekdayOfferConditionDTO(List.of(DayOfWeek.MONDAY)));

        List<OfferBenefitDTO> benefits = List.of(
                new FixedAmountOfferBenefitDTO(50.0f),
                new ProductCategoryPercentageDiscountOfferBenefitDTO("Comida", 10));

        OfferCreateDTO dto = new OfferCreateDTO(
                "Test Offer",
                "Test Description",
                conditions,
                benefits);

        // When
        Offer offer = dto.asOffer();

        // Then
        assertEquals("Test Offer", offer.getName());
        assertEquals("Test Description", offer.getDescription());
        assertFalse(offer.isAvailable()); // Default is false
        assertEquals(2, offer.getConditions().size());
        assertEquals(2, offer.getBenefits().size());

        assertInstanceOf(MinAmountOfferCondition.class, offer.getConditions().get(0));
        assertInstanceOf(WeekdayOfferCondition.class, offer.getConditions().get(1));
        assertInstanceOf(FixedAmountOfferBenefit.class, offer.getBenefits().get(0));
        assertInstanceOf(ProductCategoryPercentageDiscountOfferBenefit.class, offer.getBenefits().get(1));
    }

    @Test
    void offerCreateDtoShouldHandleEmptyConditionsAndBenefits() {
        // Given
        OfferCreateDTO dto = new OfferCreateDTO(
                "Simple Offer",
                "No conditions or benefits",
                null,
                null);

        // When
        Offer offer = dto.asOffer();

        // Then
        assertEquals("Simple Offer", offer.getName());
        assertNotNull(offer.getConditions());
        assertNotNull(offer.getBenefits());
    }
}
