package ar.uba.fi.ingsoft1.canteen.offers;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OfferProduct {
    @EmbeddedId
    private OfferProductId id;

    @ManyToOne
    @MapsId("promotionId")
    private Offer offer;

    @ManyToOne
    @MapsId("productId")
    private Product product;

    @Column(nullable = false)
    private int quantity;

    public OfferProduct(Offer offer, Product product, int quantity) {
        this.id = new OfferProductId(offer.getId(),  product.getId());
        this.offer = offer;
        this.product =product;
        this.quantity = quantity;
    }

}
