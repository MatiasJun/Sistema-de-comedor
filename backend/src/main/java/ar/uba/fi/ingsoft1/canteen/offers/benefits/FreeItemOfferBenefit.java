package ar.uba.fi.ingsoft1.canteen.offers.benefits;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import lombok.Getter;

@Getter
public abstract class FreeItemOfferBenefit implements OfferBenefit {
    private final Integer quantity;

    public FreeItemOfferBenefit(Integer quantity) {
        this.quantity = quantity;
    }

    @Override
    public Float calculateDiscount(Order order) {
        return itemPrice(order) * quantity;
    }

    public abstract Float itemPrice(Order order);

}
