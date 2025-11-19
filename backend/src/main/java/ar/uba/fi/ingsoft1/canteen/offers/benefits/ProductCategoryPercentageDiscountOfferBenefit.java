package ar.uba.fi.ingsoft1.canteen.offers.benefits;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import lombok.Getter;

@Getter
public class ProductCategoryPercentageDiscountOfferBenefit extends PercentageDiscountOfferBenefit {
    private final String productCategory;

    @JsonCreator
    public ProductCategoryPercentageDiscountOfferBenefit(
            @JsonProperty("productCategory") String productCategory,
            @JsonProperty("percentage") Integer percentage) {
        super(percentage);
        this.productCategory = productCategory;
    }

    @Override
    public Float getAmount(Order order) {
        return order.findProductItem(productCategory).stream()
                .map(ii -> ii.getProduct().getPrice() * ii.getQuantity())
                .reduce(0.0f, Float::sum);
    }

}
