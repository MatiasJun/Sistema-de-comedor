package ar.uba.fi.ingsoft1.canteen.promotions;

import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PromotionProduct {
    @EmbeddedId
    private PromotionTargetId id = new PromotionTargetId();

    @ManyToOne
    @MapsId("promotionId")
    private Promotion promotion;

    @ManyToOne
    @MapsId("productId")
    private Product product;

    @Column(nullable = false)
    private int quantity;

    public PromotionProduct(Promotion promotion, Product product, int quantity) {
        this.id = new PromotionTargetId(promotion.getId(),  product.getId());
        this.promotion = promotion;
        this.product =product;
        this.quantity = quantity;
    }
}
