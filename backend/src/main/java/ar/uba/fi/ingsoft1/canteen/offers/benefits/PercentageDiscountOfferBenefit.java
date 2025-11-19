package ar.uba.fi.ingsoft1.canteen.offers.benefits;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import lombok.Getter;

@Getter
public abstract class PercentageDiscountOfferBenefit implements OfferBenefit {
    private final Integer percentage;

    public PercentageDiscountOfferBenefit(Integer percentage) {
        this.percentage = percentage;
    }

    @Override
    public Float calculateDiscount(Order order) {
        return getAmount(order) * (percentage / 100.0f);
    }

    public abstract Float getAmount(Order order);
}
