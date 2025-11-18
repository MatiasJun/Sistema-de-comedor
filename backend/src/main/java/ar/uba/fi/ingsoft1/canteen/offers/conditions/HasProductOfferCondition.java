package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
public class HasProductOfferCondition extends HasItemOfferCondition {
    private final Long productId;

    @JsonCreator
    public HasProductOfferCondition(
            @JsonProperty("productId") Long productId,
            @JsonProperty("minQuantity") Integer minQuantity) {
        super(minQuantity);
        this.productId = productId;
    }

    @Override
    protected Long countItems(ar.uba.fi.ingsoft1.canteen.orders.Order order) {
        return order.findProductItem(productId)
                .map(ii -> (long) ii.getQuantity())
                .orElse(0L);
    }

}
