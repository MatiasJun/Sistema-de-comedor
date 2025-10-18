package ar.uba.fi.ingsoft1.canteen.orders;

import java.util.Set;

public record OrderDTO(
        long id,
        Long userId,
        Set<OrderItemDTO> items
) {
    public OrderDTO(Order order) {
        this(
                order.getId(),
                order.getUserId(),
                order.getItems().stream()
                        .map(OrderItemDTO::new)
                        .collect(java.util.stream.Collectors.toSet())
        );
    }
}
