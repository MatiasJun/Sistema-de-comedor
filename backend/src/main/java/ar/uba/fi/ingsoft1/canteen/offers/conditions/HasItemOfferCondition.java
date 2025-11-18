package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import lombok.Getter;

@Getter
public abstract class HasItemOfferCondition implements OfferCondition {
    private final Integer minQuantity;

    public HasItemOfferCondition(Integer minQuantity) {
        this.minQuantity = minQuantity;
    }

    @Override
    public boolean isSatisfiedBy(Order order) {
        return countItems(order) >= minQuantity;
    }

    protected abstract Long countItems(Order order);
}
