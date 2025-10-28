package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.products.Status;
import ar.uba.fi.ingsoft1.canteen.products.InsufficientIngredientStockException;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import ar.uba.fi.ingsoft1.canteen.products.ProductIngredient;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity(name="combo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Combo {
    @Id
    @GeneratedValue
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private float price;

    @Setter
    @Column(nullable = false)
    private boolean available;

    // 👇 Nuevo campo
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.HABILITADO;

    @OneToMany(mappedBy = "combo", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ComboProduct> comboProducts = new HashSet<>();

    public Combo(String name, String description, float price, boolean available, Set<ComboProduct> comboProducts) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.available = available;
        this.comboProducts = comboProducts;
        this.status = Status.HABILITADO; // Valor por defecto
    }

    public int getAvailableStock() {
        return comboProducts.stream()
                .mapToInt(cp -> cp.getProduct().getStock() / cp.getQuantity())
                .min()
                .orElse(0);
    }

    public void checkAvailable() {
        this.available = getAvailableStock() > 0;
    }

    @Transactional
    public void useProducts() {
        for (ComboProduct cp : comboProducts) {
            Product product = cp.getProduct();
            int usedQuantity = cp.getQuantity();
            int newStock = product.getStock() - usedQuantity;

            if (newStock < 0) {
                throw new InsuficientProductStockException("No hay suficiente stock de " + product.getName());
            }
            product.useIngredients();
            product.setStock(newStock);
        }
    }

    @Transactional
    public void restoreProducts() {
        for (ComboProduct cp : comboProducts) {
            Product product = cp.getProduct();
            int usedQuantity = cp.getQuantity();
            int newStock = product.getStock() + usedQuantity;

            product.restoreIngredients();
            product.setStock(newStock);
        }
    }
}
