package ar.uba.fi.ingsoft1.canteen.offers.conditions;

public record MinAmountOfferConditionDTO(Double minAmount) implements OfferConditionDTO {

    @Override
    public OfferCondition asOfferCondition() {
        return new MinAmountOfferCondition(minAmount);
    }
}
