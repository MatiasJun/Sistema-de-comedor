package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import lombok.Getter;

@Getter
public class MinAmountOfferCondition implements OfferCondition {
    private final Double minAmount;

    @JsonCreator
    public MinAmountOfferCondition(@JsonProperty("minAmount") Double minAmount) {
        this.minAmount = minAmount;
    }

    @Override
    public boolean isSatisfiedBy(Order order) {
        return order.getTotalAmount() >= minAmount;
    }

}
