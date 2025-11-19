package ar.uba.fi.ingsoft1.canteen.offers.conditions;

public record HasComboOfferConditionDTO(Long comboId, Integer minQuantity) implements OfferConditionDTO {

    @Override
    public OfferCondition asOfferCondition() {
        return new HasComboOfferCondition(comboId, minQuantity);
    }
}
