package ar.uba.fi.ingsoft1.canteen.offers.conditions;

public record HasProductOfferConditionDTO(Long productId, Integer minQuantity) implements OfferConditionDTO {

    @Override
    public OfferCondition asOfferCondition() {
        return new HasProductOfferCondition(productId, minQuantity);
    }
}
