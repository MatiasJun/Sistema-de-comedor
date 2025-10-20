package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public record OrderCreateDTO(
        @NotNull Set<ProductQuantityDTO> products
) {
    public Order asOrder(Long userId, Function<Long, Product> productFinder, LocalDateTime dateTime) {

        Order order = new Order(userId, dateTime);

        // Relacionamos productos con cantidades en el pedido
        List<OrderItem> items = products.stream()
                .map(pq -> new OrderItem(
                        order,
                        productFinder.apply(pq.productId()),
                        pq.quantity()
                ))
                .collect(Collectors.toList());

        order.setItems(items);
        return order;
    }
}
