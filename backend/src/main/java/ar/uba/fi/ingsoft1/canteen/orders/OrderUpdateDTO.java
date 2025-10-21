package ar.uba.fi.ingsoft1.canteen.orders;

import java.util.Optional;



public record OrderUpdateDTO(
        Optional<OrderStatus> status
) {
    public Order applyTo(Order order) {
        status.ifPresent(order::setStatus);
        return order;
    }
}
