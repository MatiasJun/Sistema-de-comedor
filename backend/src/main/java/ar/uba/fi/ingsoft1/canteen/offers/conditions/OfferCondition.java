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
        @JsonSubTypes.Type(value = HasComboOfferCondition.class, name = "HAS_COMBO_ITEM")
})
public interface OfferCondition {
    public boolean isSatisfiedBy(Order order);
}
