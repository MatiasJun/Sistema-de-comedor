package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.products.Product;

public record OrderItemDTO(
        Long productId,
        String productName,
        int quantity
) {
    public OrderItemDTO(OrderItem item) {
        this(
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity()
        );
    }
}
