package ar.uba.fi.ingsoft1.canteen.offers;

import ar.uba.fi.ingsoft1.canteen.offers.benefits.*;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;

import static org.junit.jupiter.api.Assertions.*;

class JacksonDeserializationTest {

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    // ========== Condition Deserialization Tests ==========

    @Test
    void shouldDeserializeWeekdayOfferConditionDto() throws JsonProcessingException {
        // Given
        String json = """
                {
                    "type": "WEEKDAY",
                    "weekdays": ["MONDAY", "FRIDAY"]
                }
                """;

        // When
        OfferConditionDTO condition = objectMapper.readValue(json, OfferConditionDTO.class);

        // Then
        assertInstanceOf(WeekdayOfferConditionDTO.class, condition);
        WeekdayOfferConditionDTO weekdayDto = (WeekdayOfferConditionDTO) condition;
        assertEquals(2, weekdayDto.weekdays().size());
        assertTrue(weekdayDto.weekdays().contains(DayOfWeek.MONDAY));
    }

    @Test
    void shouldDeserializeMinAmountOfferConditionDto() throws JsonProcessingException {
        // Given
        String json = """
                {
                    "type": "MINIMUM_TOTAL_AMOUNT",
                    "minAmount": 250.50
                }
                """;

        // When
        OfferConditionDTO condition = objectMapper.readValue(json, OfferConditionDTO.class);

        // Then
        assertInstanceOf(MinAmountOfferConditionDTO.class, condition);
        MinAmountOfferConditionDTO minAmountDto = (MinAmountOfferConditionDTO) condition;
        assertEquals(250.50, minAmountDto.minAmount());
    }

    @Test
    void shouldDeserializeHasProductCategoryOfferConditionDto() throws JsonProcessingException {
        // Given
        String json = """
                {
                    "type": "HAS_PRODUCT_CATEGORY_ITEM",
                    "productCategory": "Comida",
                    "minQuantity": 3
                }
                """;

        // When
        OfferConditionDTO condition = objectMapper.readValue(json, OfferConditionDTO.class);

        // Then
        assertInstanceOf(HasProductCategoryOfferConditionDTO.class, condition);
        HasProductCategoryOfferConditionDTO categoryDto = (HasProductCategoryOfferConditionDTO) condition;
        assertEquals("Comida", categoryDto.productCategory());
        assertEquals(3, categoryDto.minQuantity());
    }

    @Test
    void shouldDeserializeHasProductOfferConditionDto() throws JsonProcessingException {
        // Given
        String json = """
                {
                    "type": "HAS_PRODUCT_ITEM",
                    "productId": 42,
                    "minQuantity": 2
                }
                """;

        // When
        OfferConditionDTO condition = objectMapper.readValue(json, OfferConditionDTO.class);

        // Then
        assertInstanceOf(HasProductOfferConditionDTO.class, condition);
        HasProductOfferConditionDTO productDto = (HasProductOfferConditionDTO) condition;
        assertEquals(42L, productDto.productId());
        assertEquals(2, productDto.minQuantity());
    }

    @Test
    void shouldDeserializeHasComboOfferConditionDto() throws JsonProcessingException {
        // Given
        String json = """
                {
                    "type": "HAS_COMBO_ITEM",
                    "comboId": 10,
                    "minQuantity": 1
                }
                """;

        // When
        OfferConditionDTO condition = objectMapper.readValue(json, OfferConditionDTO.class);

        // Then
        assertInstanceOf(HasComboOfferConditionDTO.class, condition);
        HasComboOfferConditionDTO comboDto = (HasComboOfferConditionDTO) condition;
        assertEquals(10L, comboDto.comboId());
        assertEquals(1, comboDto.minQuantity());
    }

    // ========== Benefit Deserialization Tests ==========

    @Test
    void shouldDeserializeFixedAmountOfferBenefitDto() throws JsonProcessingException {
        // Given
        String json = """
                {
                    "type": "FIXED_AMOUNT",
                    "amount": 50.0
                }
                """;

        // When
        OfferBenefitDTO benefit = objectMapper.readValue(json, OfferBenefitDTO.class);

        // Then
        assertInstanceOf(FixedAmountOfferBenefitDTO.class, benefit);
        FixedAmountOfferBenefitDTO fixedDto = (FixedAmountOfferBenefitDTO) benefit;
        assertEquals(50.0f, fixedDto.amount());
    }

    @Test
    void shouldDeserializeProductCategoryPercentageDiscountOfferBenefitDto() throws JsonProcessingException {
        // Given
        String json = """
                {
                    "type": "PRODUCT_CATEGORY_PERCENTAGE_DISCOUNT",
                    "productCategory": "Bebida",
                    "percentage": 20
                }
                """;

        // When
        OfferBenefitDTO benefit = objectMapper.readValue(json, OfferBenefitDTO.class);

        // Then
        assertInstanceOf(ProductCategoryPercentageDiscountOfferBenefitDTO.class, benefit);
        ProductCategoryPercentageDiscountOfferBenefitDTO percentageDto = (ProductCategoryPercentageDiscountOfferBenefitDTO) benefit;
        assertEquals("Bebida", percentageDto.productCategory());
        assertEquals(20, percentageDto.percentage());
    }

    @Test
    void shouldDeserializeFreeProductOfferBenefitDto() throws JsonProcessingException {
        // Given
        String json = """
                {
                    "type": "FREE_PRODUCT",
                    "productId": 5,
                    "quantity": 2
                }
                """;

        // When
        OfferBenefitDTO benefit = objectMapper.readValue(json, OfferBenefitDTO.class);

        // Then
        assertInstanceOf(FreeProductOfferBenefitDTO.class, benefit);
        FreeProductOfferBenefitDTO freeDto = (FreeProductOfferBenefitDTO) benefit;
        assertEquals(5L, freeDto.productId());
        assertEquals(2, freeDto.quantity());
    }

    // ========== Model Deserialization Tests ==========

    @Test
    void shouldDeserializeWeekdayOfferConditionModel() throws JsonProcessingException {
        // Given
        String json = """
                {
                    "type": "WEEKDAY",
                    "weekdays": ["SATURDAY", "SUNDAY"]
                }
                """;

        // When
        OfferCondition condition = objectMapper.readValue(json, OfferCondition.class);

        // Then
        assertInstanceOf(WeekdayOfferCondition.class, condition);
        WeekdayOfferCondition weekday = (WeekdayOfferCondition) condition;
        assertTrue(weekday.getWeekdays().contains(DayOfWeek.SATURDAY));
    }

    @Test
    void shouldDeserializeFixedAmountOfferBenefitModel() throws JsonProcessingException {
        // Given
        String json = """
                {
                    "type": "FIXED_AMOUNT",
                    "amount": 75.5
                }
                """;

        // When
        OfferBenefit benefit = objectMapper.readValue(json, OfferBenefit.class);

        // Then
        assertInstanceOf(FixedAmountOfferBenefit.class, benefit);
        FixedAmountOfferBenefit fixed = (FixedAmountOfferBenefit) benefit;
        assertEquals(75.5f, fixed.getAmount());
    }

    // ========== OfferCreateDTO Deserialization Test ==========

    @Test
    void shouldDeserializeCompleteOfferCreateDto() throws JsonProcessingException {
        // Given
        String json = """
                {
                    "name": "Weekend Special",
                    "description": "20% off on weekends",
                    "conditions": [
                        {
                            "type": "WEEKDAY",
                            "weekdays": ["SATURDAY", "SUNDAY"]
                        },
                        {
                            "type": "MINIMUM_TOTAL_AMOUNT",
                            "minAmount": 100.0
                        }
                    ],
                    "benefits": [
                        {
                            "type": "PRODUCT_CATEGORY_PERCENTAGE_DISCOUNT",
                            "productCategory": "Comida",
                            "percentage": 20
                        },
                        {
                            "type": "FIXED_AMOUNT",
                            "amount": 10.0
                        }
                    ]
                }
                """;

        // When
        OfferCreateDTO dto = objectMapper.readValue(json, OfferCreateDTO.class);

        // Then
        assertEquals("Weekend Special", dto.name());
        assertEquals("20% off on weekends", dto.description());
        assertEquals(2, dto.conditions().size());
        assertEquals(2, dto.benefits().size());

        assertInstanceOf(WeekdayOfferConditionDTO.class, dto.conditions().get(0));
        assertInstanceOf(MinAmountOfferConditionDTO.class, dto.conditions().get(1));
        assertInstanceOf(ProductCategoryPercentageDiscountOfferBenefitDTO.class, dto.benefits().get(0));
        assertInstanceOf(FixedAmountOfferBenefitDTO.class, dto.benefits().get(1));
    }

    @Test
    void shouldFailDeserializationWithInvalidType() {
        // Given: invalid type
        String json = """
                {
                    "type": "INVALID_TYPE",
                    "minAmount": 100.0
                }
                """;

        // Then: should throw exception
        assertThrows(JsonProcessingException.class, () -> {
            objectMapper.readValue(json, OfferConditionDTO.class);
        });
    }

    @Test
    void shouldDeserializeWithDefaultValueForMissingOptionalField() throws JsonProcessingException {
        // Given: missing minAmount field (Double allows null)
        String json = """
                {
                    "type": "MINIMUM_TOTAL_AMOUNT"
                }
                """;

        // When
        OfferConditionDTO condition = objectMapper.readValue(json, OfferConditionDTO.class);

        // Then: should deserialize successfully
        assertInstanceOf(MinAmountOfferConditionDTO.class, condition);
    }
}