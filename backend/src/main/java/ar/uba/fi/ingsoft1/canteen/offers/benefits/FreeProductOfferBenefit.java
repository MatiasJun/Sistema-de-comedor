package ar.uba.fi.ingsoft1.canteen.offers.benefits;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import lombok.Getter;

@Getter
public class FreeProductOfferBenefit extends FreeItemOfferBenefit {

    private final Long productId;

    @JsonCreator
    public FreeProductOfferBenefit(
            @JsonProperty("quantity") Integer quantity,
            @JsonProperty("productId") Long productId) {
        super(quantity);
        this.productId = productId;
    }

    @Override
    public Float itemPrice(Order order) {
        return order.findProductItem(productId)
                .map(ii -> ii.getProduct().getPrice())
                .orElse(0.0f);
    }

}
