package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ar.uba.fi.ingsoft1.canteen.orders.Order;

public class UserHasEmailDomainOfferCondition implements OfferCondition {

    private final String emailDomain;

    @JsonCreator
    public UserHasEmailDomainOfferCondition(@JsonProperty("emailDomain") String emailDomain) {
        this.emailDomain = emailDomain;
    }

    @Override
    public boolean isSatisfiedBy(Order order) {
        String userEmail = order.getUser().getMail();

        return userEmail.endsWith("@" + emailDomain);
    }

    public String getEmailDomain() {
        return emailDomain;
    }
}
