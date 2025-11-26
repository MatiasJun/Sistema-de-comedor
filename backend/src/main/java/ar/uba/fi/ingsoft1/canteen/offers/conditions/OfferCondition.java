package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import ar.uba.fi.ingsoft1.canteen.orders.Order;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = WeekdayOfferCondition.class, name = "WEEKDAY"),
        @JsonSubTypes.Type(value = MinAmountOfferCondition.class, name = "MINIMUM_TOTAL_AMOUNT"),
        @JsonSubTypes.Type(value = HasProductCategoryOfferCondition.class, name = "HAS_PRODUCT_CATEGORY_ITEM"),
        @JsonSubTypes.Type(value = HasProductOfferCondition.class, name = "HAS_PRODUCT_ITEM"),
        @JsonSubTypes.Type(value = HasComboOfferCondition.class, name = "HAS_COMBO_ITEM"),
        @JsonSubTypes.Type(value = IsAfterTimeOfferCondition.class, name = "IS_AFTER_TIME"),
        @JsonSubTypes.Type(value = UserHasEmailDomainOfferCondition.class, name = "USER_HAS_EMAIL_DOMAIN")
})
public interface OfferCondition {
    public boolean isSatisfiedBy(Order order);
}
