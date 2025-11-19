package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.canteen.user.User;
import ar.uba.fi.ingsoft1.canteen.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("orderSecurity")
@RequiredArgsConstructor
public class OrderSecurity {

    private final OrderService orderService;
    private final UserRepository userRepository;

    public boolean isOwner(Authentication authentication, Long orderId) {

        var orderOpt = orderService.getOrderById(orderId);
        if (orderOpt.isEmpty()) {
            return false;
        }

        OrderDTO order = orderOpt.get();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();

        Optional<User> userOpt = userRepository.findByMail(userDetails.username());
        if (userOpt.isEmpty()) {
            return false;
        }

        Long currentUserId = userOpt.get().getId();

        return order.userId() == currentUserId;
    }

}
