package ar.uba.fi.ingsoft1.canteen.promotions;

import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PromotionCombo{
    @EmbeddedId
    private PromotionTargetId id = new PromotionTargetId();

    @ManyToOne
    @MapsId("promotionId")
    private Promotion promotion;

    @ManyToOne
    @MapsId("comboId")
    private Combo combo;

    @Column(nullable = false)
    private int quantity;  // por ejemplo 2 en 2x1

    public PromotionCombo(Promotion promotion, Combo combo, int quantity) {
        this.id = new PromotionTargetId(promotion.getId(),  combo.getId());
        this.promotion = promotion;
        this.combo = combo;
        this.quantity = quantity;
    }
}
