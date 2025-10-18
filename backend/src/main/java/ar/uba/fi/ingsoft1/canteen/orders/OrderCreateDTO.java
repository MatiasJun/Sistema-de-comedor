package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public record OrderCreateDTO(
        @NotNull Long userId,
        @NotNull Set<ProductQuantityDTO> products
) {
    public Order asOrder(Function<Long, Product> productFinder) {

        Order order = new Order(userId);

        // Relacionamos productos con cantidades en el pedido
        Set<OrderItem> items = products.stream()
                .map(pq -> new OrderItem(
                        order,
                        productFinder.apply(pq.productId()),
                        pq.quantity()
                ))
                .collect(Collectors.toSet());

        order.setItems(items);
        return order;
    }
}
