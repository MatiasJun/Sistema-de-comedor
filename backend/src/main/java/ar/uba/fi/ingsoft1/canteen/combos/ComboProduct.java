package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComboProduct {

    @EmbeddedId
    private ComboProductId id = new ComboProductId();

    @ManyToOne
    @MapsId("comboId")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Combo combo;

    @ManyToOne
    @MapsId("productId")
    private Product product;

    @Column(nullable = false)
    private int quantity = 1;

    public ComboProduct(Combo combo, Product product, int quantity) {
        this.combo = combo;
        this.product = product;
        this.quantity = quantity;
    }
}
