package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import lombok.Getter;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.summingInt;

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
        // Check if there exists at least one product ID with >= minQuantity items
        // Returns the quantity if found, 0 otherwise
        return order.findProductItem(productCategory).stream()
                .collect(groupingBy(
                        item -> item.getProduct().getId(),
                        summingInt(item -> item.getQuantity())))
                .values().stream()
                .filter(quantity -> quantity >= getMinQuantity())
                .findFirst()
                .map(Integer::longValue)
                .orElse(0L);
    }

}
