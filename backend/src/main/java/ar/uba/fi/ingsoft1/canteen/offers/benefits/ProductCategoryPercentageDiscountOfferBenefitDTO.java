package ar.uba.fi.ingsoft1.canteen.offers.benefits;

public record ProductCategoryPercentageDiscountOfferBenefitDTO(
        String productCategory,
        Integer percentage) implements OfferBenefitDTO {

    @Override
    public OfferBenefit asOfferBenefit() {
        return new ProductCategoryPercentageDiscountOfferBenefit(productCategory, percentage);
    }
}
