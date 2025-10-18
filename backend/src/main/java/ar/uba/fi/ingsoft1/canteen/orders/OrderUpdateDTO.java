package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import java.util.Optional;

public record OrderUpdateDTO(
        Optional<Long> userId
) {
    public Order applyTo(Order order) {
        userId.ifPresent(orderId -> order.setUserId(orderId));
        return order;
    }
}
