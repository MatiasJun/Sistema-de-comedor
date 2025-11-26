package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
                @JsonSubTypes.Type(value = WeekdayOfferConditionDTO.class, name = "WEEKDAY"),
                @JsonSubTypes.Type(value = MinAmountOfferConditionDTO.class, name = "MINIMUM_TOTAL_AMOUNT"),
                @JsonSubTypes.Type(value = HasProductCategoryOfferConditionDTO.class, name = "HAS_PRODUCT_CATEGORY_ITEM"),
                @JsonSubTypes.Type(value = HasProductOfferConditionDTO.class, name = "HAS_PRODUCT_ITEM"),
                @JsonSubTypes.Type(value = HasComboOfferConditionDTO.class, name = "HAS_COMBO_ITEM"),
                @JsonSubTypes.Type(value = IsAfterTimeOfferConditionDTO.class, name = "IS_AFTER_TIME"),
                @JsonSubTypes.Type(value = UserHasEmailDomainOfferConditionDTO.class, name = "USER_HAS_EMAIL_DOMAIN")
})
public sealed interface OfferConditionDTO permits
                WeekdayOfferConditionDTO,
                MinAmountOfferConditionDTO,
                HasProductCategoryOfferConditionDTO,
                HasProductOfferConditionDTO,
                HasComboOfferConditionDTO,
                IsAfterTimeOfferConditionDTO,
                UserHasEmailDomainOfferConditionDTO {

        OfferCondition asOfferCondition();
}
