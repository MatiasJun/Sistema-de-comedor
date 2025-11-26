package ar.uba.fi.ingsoft1.canteen.offers.conditions;

public record UserHasEmailDomainOfferConditionDTO(String emailDomain) implements OfferConditionDTO {

    @Override
    public OfferCondition asOfferCondition() {
        return new UserHasEmailDomainOfferCondition(emailDomain);
    }
}
