package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import ar.uba.fi.ingsoft1.canteen.orders.OrderComboItem;
import lombok.Getter;

@Getter
public class HasComboOfferCondition extends HasItemOfferCondition {
    private final Long comboId;

    @JsonCreator
    public HasComboOfferCondition(
            @JsonProperty("comboId") Long comboId,
            @JsonProperty("minQuantity") Integer minQuantity) {
        super(minQuantity);
        this.comboId = comboId;
    }

    @Override
    protected Long countItems(Order order) {
        return (long) order.findComboItem(comboId)
                .map(OrderComboItem::getQuantity)
                .orElse(0);
    }

}
