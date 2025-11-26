package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonFormat;

import ar.uba.fi.ingsoft1.canteen.orders.Order;

import java.time.LocalTime;

public class IsAfterTimeOfferCondition implements OfferCondition {

    @JsonFormat(pattern = "HH:mm")
    private final LocalTime time;

    @JsonCreator
    public IsAfterTimeOfferCondition(@JsonProperty("time") @JsonFormat(pattern = "HH:mm") LocalTime time) {
        this.time = time;
    }

    @Override
    public boolean isSatisfiedBy(Order order) {
        LocalTime orderTime = order.getDatetime().toLocalTime().minusHours(3);

        return orderTime.isAfter(time);
    }

    public LocalTime getTime() {
        return time;
    }
}
