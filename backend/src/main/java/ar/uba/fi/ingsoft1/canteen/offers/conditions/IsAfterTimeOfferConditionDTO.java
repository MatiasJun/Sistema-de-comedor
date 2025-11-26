package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalTime;

public record IsAfterTimeOfferConditionDTO(
        @JsonFormat(pattern = "HH:mm") LocalTime time) implements OfferConditionDTO {

    @Override
    public OfferCondition asOfferCondition() {
        return new IsAfterTimeOfferCondition(time);
    }
}
