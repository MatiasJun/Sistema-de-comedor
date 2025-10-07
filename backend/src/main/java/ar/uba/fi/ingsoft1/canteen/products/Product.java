package ar.uba.fi.ingsoft1.canteen.products;

import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

        @Id
        @GeneratedValue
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


    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProductIngredient> productIngredients = new HashSet<>();


    @ManyToMany(mappedBy = "products")
    private Set<Combo> combos;

    public Product(String name, String description, String category, float price, int stock,  Set<ProductIngredient> productIngredient, Set <Combo> combos ) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.productIngredients = productIngredient;
        this.combos = combos;
    }

    public int getAvailableStock() {

        return productIngredients.stream()
                .mapToInt(pi -> pi.getIngredient().getStock() / pi.getQuantity())
                .min()
                .orElse(0);
    }
}
