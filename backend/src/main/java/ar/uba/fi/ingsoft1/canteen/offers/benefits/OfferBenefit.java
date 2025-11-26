package ar.uba.fi.ingsoft1.canteen.offers.benefits;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import ar.uba.fi.ingsoft1.canteen.orders.Order;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = FixedAmountOfferBenefit.class, name = "FIXED_AMOUNT"),
        @JsonSubTypes.Type(value = ProductCategoryPercentageDiscountOfferBenefit.class, name = "PRODUCT_CATEGORY_PERCENTAGE_DISCOUNT"),
        @JsonSubTypes.Type(value = FreeProductOfferBenefit.class, name = "FREE_PRODUCT"),
        @JsonSubTypes.Type(value = ProductCategoryRatioBenefit.class, name = "PRODUCT_CATEGORY_RATIO"),
        @JsonSubTypes.Type(value = FullOrderPercentageDiscountOfferBenefit.class, name = "FULL_ORDER_PERCENTAGE_DISCOUNT")
})
public interface OfferBenefit {
    Float calculateDiscount(Order order);
}
