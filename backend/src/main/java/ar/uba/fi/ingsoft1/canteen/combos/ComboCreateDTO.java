package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import jakarta.validation.constraints.NotNull;

import java.util.HashSet;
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
        Set<ProductQuantityDTO> products
){

        public Combo asCombo(Function<Long, Product> productResolver) {
        Combo combo = new Combo(name, description, price, available, new HashSet<>());

        Set<ComboProduct> comboProducts = products.stream()
                .map(pq -> {
                    Product product = productResolver.apply(pq.productId());
                    return new ComboProduct(combo, product, pq.quantity());
                })
                .collect(Collectors.toSet());

        combo.setComboProducts(comboProducts);
        return combo;
        }
}
