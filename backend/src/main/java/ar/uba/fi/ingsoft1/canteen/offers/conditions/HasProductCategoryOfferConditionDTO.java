package ar.uba.fi.ingsoft1.canteen.offers.conditions;

public record HasProductCategoryOfferConditionDTO(String productCategory, Integer minQuantity)
        implements OfferConditionDTO {

    @Override
    public OfferCondition asOfferCondition() {
        return new HasProductCategoryOfferCondition(productCategory, minQuantity);
    }
}
