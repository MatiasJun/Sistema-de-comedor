package ar.uba.fi.ingsoft1.canteen.offers;

import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OfferCombo {
    @EmbeddedId
    private OfferComboId id = new OfferComboId();

    @ManyToOne
    @MapsId("promotionId")
    private Offer offer;

    @ManyToOne
    @MapsId("comboId")
    private Combo combo;

    @Column(nullable = false)
    private int quantity;  // por ejemplo 2 en 2x1

    public OfferCombo(Offer offer, Combo combo, int quantity) {
        this.id = new OfferComboId(offer.getId(),  combo.getId());
        this.offer = offer;
        this.combo = combo;
        this.quantity = quantity;
    }
}
