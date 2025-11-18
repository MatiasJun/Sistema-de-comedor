package ar.uba.fi.ingsoft1.canteen.orders;

import java.util.List;

public record OrderResponseDTO(
        Long id,
        String status,
        // String time,
        List<OrderItemDTO> items,
        Double total) {
    public static OrderResponseDTO fromEntity(Order o) {

        return new OrderResponseDTO(
                o.getId(),
                o.getStatus().name(),
                // o.getTimeCreated().toString(),
                o.getItems().stream().map(OrderItemDTO::fromEntity).toList(),
                Math.round(o.getTotalAmount() * 100.0) / 100.0);
    }
}
