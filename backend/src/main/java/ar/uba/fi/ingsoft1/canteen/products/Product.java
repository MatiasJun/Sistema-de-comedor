package ar.uba.fi.ingsoft1.canteen.products;

import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import ar.uba.fi.ingsoft1.canteen.ingredients.Ingredient;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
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
    private boolean available;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.HABILITADO;

    @Column(name = "image")
    private byte[] image;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Set<ProductIngredient> productIngredients = new HashSet<>();

    public Product(String name, String description, String category, float price,
                   Set<ProductIngredient> productIngredient, Set<Combo> combos, boolean available) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.productIngredients = productIngredient;
        this.available = available;
        this.status = Status.HABILITADO; // Valor por defecto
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

    @Transactional
    public void useIngredients(int quantityProductsMade) {
        for (ProductIngredient pi : productIngredients) {
            Ingredient ingredient = pi.getIngredient();
            int usedQuantity = pi.getQuantity();
            int newStock = ingredient.getStock() - usedQuantity * quantityProductsMade;

            if (newStock < 0) {
                throw new InsufficientIngredientStockException("No hay suficiente stock de " + ingredient.getName());
            }
            ingredient.setStock(newStock);
        }
    }

    @Transactional
    public void restoreIngredients(int quantityProductsMade) {
        for (ProductIngredient pi : productIngredients) {
            Ingredient ingredient = pi.getIngredient();
            int usedQuantity = pi.getQuantity();
            int newStock = ingredient.getStock() + usedQuantity * quantityProductsMade;
            ingredient.setStock(newStock);
        }
    }

/*
    public void recalculateStock() {
        if (productIngredients == null || productIngredients.isEmpty()) {
            this.stock = 0;
            return;
        }
        this.stock = productIngredients.stream()
                .mapToInt(pi -> {
                    Ingredient ing = pi.getIngredient();
                    int available1 = ing.getStock();
                    int required = pi.getQuantity();
                    return available1 / required;
                })
                .min()
                .orElse(0);
    }
 */
}
