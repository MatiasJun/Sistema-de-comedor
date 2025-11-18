package ar.uba.fi.ingsoft1.canteen.offers.benefits;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = FixedAmountOfferBenefitDTO.class, name = "FIXED_AMOUNT"),
        @JsonSubTypes.Type(value = ProductCategoryPercentageDiscountOfferBenefitDTO.class, name = "PRODUCT_CATEGORY_PERCENTAGE_DISCOUNT"),
        @JsonSubTypes.Type(value = FreeProductOfferBenefitDTO.class, name = "FREE_PRODUCT")
})
public sealed interface OfferBenefitDTO permits
        FixedAmountOfferBenefitDTO,
        ProductCategoryPercentageDiscountOfferBenefitDTO,
        FreeProductOfferBenefitDTO {

    OfferBenefit asOfferBenefit();
}
