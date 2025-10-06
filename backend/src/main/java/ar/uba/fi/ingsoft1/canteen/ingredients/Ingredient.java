package ar.uba.fi.ingsoft1.canteen.ingredients;


import ar.uba.fi.ingsoft1.canteen.products.Product;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ingredient {
    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private int stock;

    @ManyToMany(mappedBy = "ingredients")
    private Set<Product> products;

    public Ingredient(String name, int stock, Set<Product> products ) {
        this.name = name;
        this.stock = stock;
        this.products = products;
    }
}
