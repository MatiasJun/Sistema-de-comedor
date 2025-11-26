package ar.uba.fi.ingsoft1.canteen.offers.conditions;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import ar.uba.fi.ingsoft1.canteen.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserHasEmailDomainOfferConditionTest {

    private Order order;
    private User user;

    @BeforeEach
    void setUp() {
        order = new Order(1L, LocalDateTime.now());
        user = new User();
        user.setId(1L);
        order.setUser(user);
    }

    @Test
    void shouldSatisfyWhenUserEmailMatchesDomain() {
        // Given: condition requires fiuba.ar domain
        UserHasEmailDomainOfferCondition condition = new UserHasEmailDomainOfferCondition("fiuba.ar");

        // When: user has email with fiuba.ar domain
        user.setMail("student@fiuba.ar");

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldSatisfyWhenUserEmailHasSubdomainAndMatchesMainDomain() {
        // Given: condition requires example.com domain
        UserHasEmailDomainOfferCondition condition = new UserHasEmailDomainOfferCondition("example.com");

        // When: user has email ending with @example.com
        user.setMail("user@example.com");

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenUserEmailDoesNotMatchDomain() {
        // Given: condition requires fiuba.ar domain
        UserHasEmailDomainOfferCondition condition = new UserHasEmailDomainOfferCondition("fiuba.ar");

        // When: user has email with different domain
        user.setMail("student@gmail.com");

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldNotSatisfyWhenUserEmailHasSimilarButDifferentDomain() {
        // Given: condition requires fiuba.ar domain
        UserHasEmailDomainOfferCondition condition = new UserHasEmailDomainOfferCondition("fiuba.ar");

        // When: user has email with similar but different domain
        user.setMail("student@fi.uba.ar");

        // Then: condition should not be satisfied
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldBeCaseSensitiveForDomain() {
        // Given: condition requires fiuba.ar domain (lowercase)
        UserHasEmailDomainOfferCondition condition = new UserHasEmailDomainOfferCondition("fiuba.ar");

        // When: user has email with uppercase domain
        user.setMail("student@FIUBA.AR");

        // Then: condition should not be satisfied (case sensitive)
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldWorkWithDifferentDomainExtensions() {
        // Given: condition requires company.com domain
        UserHasEmailDomainOfferCondition condition = new UserHasEmailDomainOfferCondition("company.com");

        // When: user has email with .com.ar extension
        user.setMail("employee@company.com.ar");

        // Then: condition should not be satisfied (different extension)
        assertFalse(condition.isSatisfiedBy(order));
    }

    @Test
    void shouldSatisfyWithComplexEmailPrefix() {
        // Given: condition requires university.edu domain
        UserHasEmailDomainOfferCondition condition = new UserHasEmailDomainOfferCondition("university.edu");

        // When: user has complex email prefix but correct domain
        user.setMail("john.doe+test123@university.edu");

        // Then: condition should be satisfied
        assertTrue(condition.isSatisfiedBy(order));
    }
}
