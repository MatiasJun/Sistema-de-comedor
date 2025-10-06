package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

record ComboCreateDTO (
        @NotNull String name,
        @NotNull String description,
        @NotNull float price,
        @NotNull boolean available,
        Set<Long> productsId
){
    public Combo asCombo(Function<Long, Product> productFinder) {
        Set<Product> products = productsId.stream()
                .map(productFinder)
                .collect(Collectors.toSet());

        return new Combo(name, description, price, available, products);
    }

}
