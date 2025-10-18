package ar.uba.fi.ingsoft1.canteen.combos;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity (name="combo")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Combo {
    @Id
    @GeneratedValue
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

    @OneToMany(mappedBy = "combo", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ComboProduct> comboProducts = new HashSet<>();

    public Combo(String name, String description, float price, boolean available, Set<ComboProduct> comboProducts) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.available = available;
        this.comboProducts = comboProducts;
    }

    public int getAvailableStock() {
        return comboProducts.stream()
                .mapToInt(cp -> cp.getProduct().getAvailableStock() / cp.getQuantity())
                .min()
                .orElse(0);
    }

    public void checkAvailable() {
        this.available = getAvailableStock() > 0;
    }


}
