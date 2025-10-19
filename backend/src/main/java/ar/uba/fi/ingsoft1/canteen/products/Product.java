package ar.uba.fi.ingsoft1.canteen.products;

import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity(name="product")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false, unique = true)
        private String name;

        @Column(nullable = false)
        private String description;

        @Column(nullable = false)
        private String category;

        @Column(nullable = false)
        private float price;

        @Column(nullable = false)
        private int stock;

        @Column(nullable = false)
        private boolean available;


    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Set<ProductIngredient> productIngredients = new HashSet<>();


    public Product(String name, String description, String category, float price, int stock,  Set<ProductIngredient> productIngredient, Set <Combo> combos, boolean available) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.productIngredients = productIngredient;
        this.available = available;
    }

    public int getAvailableStock() {

        return productIngredients.stream()
                .mapToInt(pi -> pi.getIngredient().getStock() / pi.getQuantity())
                .min()
                .orElse(0);
    }

    public void checkAvailable() {
        this.available = getAvailableStock() > 0;
    }


}
