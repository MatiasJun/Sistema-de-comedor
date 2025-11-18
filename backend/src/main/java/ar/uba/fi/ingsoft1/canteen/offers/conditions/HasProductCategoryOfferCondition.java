package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import lombok.Getter;

@Getter
public class HasProductCategoryOfferCondition extends HasItemOfferCondition {
    private final String productCategory;

    @JsonCreator
    public HasProductCategoryOfferCondition(
            @JsonProperty("productCategory") String productCategory,
            @JsonProperty("minQuantity") Integer minQuantity) {
        super(minQuantity);
        this.productCategory = productCategory;
    }

    @Override
    protected Long countItems(Order order) {
        return order.findProductItem(productCategory).stream()
                .mapToLong(ii -> ii.getQuantity())
                .sum();
    }

}
