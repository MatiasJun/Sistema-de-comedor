package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

record ProductQuantityDTO(
        @NotNull Long productId,
        @NotNull Integer quantity
) {}

public record ComboCreateDTO (
        @NotNull String name,
        @NotNull String description,
        @NotNull float price,
        @NotNull boolean available,
        @NotNull Set<ProductQuantityDTO> products
){

        public Combo asCombo(Function<Long, Product> productFinder) {
        Combo combo = new Combo(name, description, price, available, null);

        Set<ComboProduct> comboProducts = products.stream()
                .map(pq -> new ComboProduct(
                        combo,
                        productFinder.apply(pq.productId()),
                        pq.quantity()
                ))
                .collect(Collectors.toSet());

        combo.setComboProducts(comboProducts);
        return combo;
        }
}
