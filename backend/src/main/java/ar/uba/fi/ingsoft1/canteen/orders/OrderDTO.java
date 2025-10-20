package ar.uba.fi.ingsoft1.canteen.orders;

import java.util.List;

public record OrderDTO(
        long id,
        String time,
        String userName,
        String userSurname,
        String status,
        List<OrderItemDTO> items
) {
    public OrderDTO(Order order) {
        this(
                order.getId(),
                order.getHour().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")),
                order.getUser().getName(),
                order.getUser().getSurname(),
                order.getStatus().toString(),
                order.getItems().stream()
                        .map(OrderItemDTO::new)
                        .collect(java.util.stream.Collectors.toList())
        );
    }
}
