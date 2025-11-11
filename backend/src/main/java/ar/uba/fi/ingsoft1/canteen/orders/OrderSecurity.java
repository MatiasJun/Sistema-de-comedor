package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("orderSecurity")
@RequiredArgsConstructor
public class OrderSecurity {

    private final OrderService orderService;

    public boolean isOwner(Authentication authentication, Long orderId) {

        var orderOpt = orderService.getOrderById(orderId);
        if (orderOpt.isEmpty()) {
            return false;
        }

        OrderDTO order = orderOpt.get();
        User principal = (User) authentication.getPrincipal();
        Long currentUserId = principal.getId();

        return order.userId() == currentUserId;
    }
}
