package ar.uba.fi.ingsoft1.canteen.orders;

public record OrderItemDTO(
        Long id,
        String productName,
        int quantity,
        float price
) {
    public static OrderItemDTO fromEntity(OrderItem item) {
        return new OrderItemDTO(
                item.getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getProduct().getPrice()  // <-- este es el cambio
        );
    }
}
