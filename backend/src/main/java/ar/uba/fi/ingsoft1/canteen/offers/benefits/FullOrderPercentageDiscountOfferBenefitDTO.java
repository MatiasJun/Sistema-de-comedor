package ar.uba.fi.ingsoft1.canteen.offers.benefits;

public record FullOrderPercentageDiscountOfferBenefitDTO(
        Integer percentage) implements OfferBenefitDTO {

    @Override
    public OfferBenefit asOfferBenefit() {
        return new FullOrderPercentageDiscountOfferBenefit(percentage);
    }
}
