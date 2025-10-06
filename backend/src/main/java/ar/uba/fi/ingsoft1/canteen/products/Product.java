package ar.uba.fi.ingsoft1.canteen.products;

import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import ar.uba.fi.ingsoft1.canteen.ingredients.Ingredient;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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

        @Column(nullable = false)
        private boolean has_ingredients;

        @ManyToMany
        @JoinTable(
                name = "product_ingredient",
                joinColumns = @JoinColumn(name = "product_id"),
                inverseJoinColumns = @JoinColumn(name = "ingredient_id")
        )
        private Set<Ingredient> ingredients;

        @ManyToMany(mappedBy = "products")
        private Set<Combo> combos;

        public Product(String name, String description, String category, float price, int stock, boolean has_ingredients,  Set<Ingredient> ingredients, Set <Combo> combos ) {
                this.name = name;
                this.description = description;
                this.category = category;
                this.price = price;
                this.stock = stock;
                this.has_ingredients = has_ingredients;
                this.ingredients = ingredients;
                this.combos = combos;
        }

    public int getAvailableStock() {
        if (!has_ingredients) {
            return stock;
        }

        if (ingredients == null || ingredients.isEmpty()) {
            return 0;
        }

        return ingredients.stream()
                .mapToInt(Ingredient::getStock)
                .min()
                .orElse(0);
    }
}
