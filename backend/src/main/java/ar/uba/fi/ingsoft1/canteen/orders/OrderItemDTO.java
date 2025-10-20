package ar.uba.fi.ingsoft1.canteen.orders;

public record OrderItemDTO(
        String productName,
        int quantity
) {
    public OrderItemDTO(OrderItem item) {
        this(
                item.getProduct().getName(),
                item.getQuantity()
        );
    }
}
