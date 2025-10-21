package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.offers.Offer;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderOfferItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Order order;

    @ManyToOne(optional = false)
    private Offer offer;

    private int quantity;

    public OrderOfferItem(Order order, Offer offer, int quantity) {
        this.order = order;
        this.offer = offer;
        this.quantity = quantity;
    }
}
