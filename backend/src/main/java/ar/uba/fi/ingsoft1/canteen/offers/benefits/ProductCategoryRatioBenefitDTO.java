package ar.uba.fi.ingsoft1.canteen.offers.benefits;

public record ProductCategoryRatioBenefitDTO(
        String productCategory,
        Integer take,
        Integer pay) implements OfferBenefitDTO {

    @Override
    public OfferBenefit asOfferBenefit() {
        return new ProductCategoryRatioBenefit(productCategory, take, pay);
    }
}
