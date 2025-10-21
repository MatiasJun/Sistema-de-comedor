package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderComboItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Order order;

    @ManyToOne(optional = false)
    private Combo combo;

    private int quantity;

    public OrderComboItem(Order order, Combo combo, int quantity) {
        this.order = order;
        this.combo = combo;
        this.quantity = quantity;
    }
}
