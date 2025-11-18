package ar.uba.fi.ingsoft1.canteen.offers.benefits;

public record FixedAmountOfferBenefitDTO(Float amount) implements OfferBenefitDTO {

    @Override
    public OfferBenefit asOfferBenefit() {
        return new FixedAmountOfferBenefit(amount);
    }
}
