package ar.uba.fi.ingsoft1.canteen.offers;

import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import ar.uba.fi.ingsoft1.canteen.offers.benefits.OfferBenefit;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.OfferCondition;
import ar.uba.fi.ingsoft1.canteen.orders.Order;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity(name = "offer")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Offer {
    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @JdbcTypeCode(SqlTypes.JSON)
    private List<OfferCondition> conditions;

    @JdbcTypeCode(SqlTypes.JSON)
    private List<OfferBenefit> benefits;

    @Column(nullable = false)
    private boolean available;

    public Offer(String name, String description, List<OfferCondition> conditions, List<OfferBenefit> benefits,
            boolean available) {
        this.name = name;
        this.description = description;
        this.conditions = conditions;
        this.benefits = benefits;
        this.available = available;
    }

    public boolean doesApplyToOrder(Order order) {
        return conditions.stream()
                .allMatch(condition -> condition.isSatisfiedBy(order));
    }

    public Double calculateDiscount(Order order) {
        return benefits.stream()
                .mapToDouble(benefit -> benefit.calculateDiscount(order))
                .sum();
    }
}
