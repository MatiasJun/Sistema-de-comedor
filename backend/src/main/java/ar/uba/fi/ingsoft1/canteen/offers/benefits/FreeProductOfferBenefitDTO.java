package ar.uba.fi.ingsoft1.canteen.offers.benefits;

public record FreeProductOfferBenefitDTO(
        Long productId,
        Integer quantity) implements OfferBenefitDTO {

    @Override
    public OfferBenefit asOfferBenefit() {
        return new FreeProductOfferBenefit(quantity, productId);
    }
}
