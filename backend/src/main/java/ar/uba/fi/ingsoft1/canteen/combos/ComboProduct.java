package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComboProduct {

    @EmbeddedId
    private ComboProductId id = new ComboProductId();

    @ManyToOne
    @MapsId("comboId")
    private Combo combo;

    @ManyToOne
    @MapsId("productId")
    private Product product;

    @Column(nullable = false)
    private int quantity = 1;

    public ComboProduct(Combo combo, Product product, int quantity) {
        this.id = new ComboProductId(combo.getId(), product.getId());
        this.combo = combo;
        this.product = product;
        this.quantity = quantity;
    }
}
