package ar.uba.fi.ingsoft1.canteen.orders;

import java.util.Optional;



public record OrderUpdateDTO(
        Optional<Long> userId
) {
    public Order applyTo(Order order) {
        userId.ifPresent(order::setUserId);
        return order;
    }
}
