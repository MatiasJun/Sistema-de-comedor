package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import java.time.DayOfWeek;
import java.util.List;

public record WeekdayOfferConditionDTO(List<DayOfWeek> weekdays) implements OfferConditionDTO {

    @Override
    public OfferCondition asOfferCondition() {
        return new WeekdayOfferCondition(weekdays);
    }
}
