package ar.uba.fi.ingsoft1.canteen.offers.benefits;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import lombok.Getter;

@Getter
public class FixedAmountOfferBenefit implements OfferBenefit {
    private final Float amount;

    @JsonCreator
    public FixedAmountOfferBenefit(@JsonProperty("amount") Float amount) {
        this.amount = amount;
    }

    @Override
    public Float calculateDiscount(Order order) {
        return amount;
    }

}
