package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import java.time.DayOfWeek;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import lombok.Getter;

@Getter
public class WeekdayOfferCondition implements OfferCondition {
    private final List<DayOfWeek> weekdays;

    @JsonCreator
    public WeekdayOfferCondition(@JsonProperty("weekdays") List<DayOfWeek> weekdays) {
        this.weekdays = weekdays;
    }

    @Override
    public boolean isSatisfiedBy(Order order) {
        return weekdays.contains(order.getDatetime().getDayOfWeek());
    }

}
