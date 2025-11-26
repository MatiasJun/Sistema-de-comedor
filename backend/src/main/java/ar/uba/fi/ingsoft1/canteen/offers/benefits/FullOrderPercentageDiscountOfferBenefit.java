package ar.uba.fi.ingsoft1.canteen.offers.benefits;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ar.uba.fi.ingsoft1.canteen.orders.Order;

public class FullOrderPercentageDiscountOfferBenefit extends PercentageDiscountOfferBenefit {

    @JsonCreator
    public FullOrderPercentageDiscountOfferBenefit(@JsonProperty("percentage") Integer percentage) {
        super(percentage);
    }

    @Override
    public Float getAmount(Order order) {
        return order.getSubtotal().floatValue();
    }
}
