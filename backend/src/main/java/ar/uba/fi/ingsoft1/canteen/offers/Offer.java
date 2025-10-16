package ar.uba.fi.ingsoft1.canteen.offers;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity(name="offer")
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

    @Column(nullable = false)
    private float price;

    @Column(nullable = false)
    private boolean available;

    @OneToMany(mappedBy = "offer", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<OfferProduct> offerProducts = new HashSet<>();

    @OneToMany(mappedBy = "offer", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<OfferCombo> offerCombos = new HashSet<>();

    public Offer(String name, String description, float price, boolean available) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.available = available;
    }


    public int getAvailableStock() {
        int productStock = offerProducts.stream()
                .mapToInt(op -> op.getProduct().getAvailableStock() / op.getQuantity())
                .min()
                .orElse(Integer.MAX_VALUE);

        int comboStock = offerCombos.stream()
                .mapToInt(oc -> oc.getCombo().getAvailableStock() / oc.getQuantity())
                .min()
                .orElse(Integer.MAX_VALUE);

        int totalStock = Math.min(productStock, comboStock);

        return totalStock == Integer.MAX_VALUE ? 0 : totalStock;
    }

    public void checkAvailable() {
        this.available = getAvailableStock() > 0;
    }

}
