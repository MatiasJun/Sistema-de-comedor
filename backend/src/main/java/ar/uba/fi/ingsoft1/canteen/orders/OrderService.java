package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.orders.OrderCreateDTO;
import ar.uba.fi.ingsoft1.canteen.orders.OrderDTO;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import ar.uba.fi.ingsoft1.canteen.products.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderDTO createOrder(OrderCreateDTO data) {
        Long userId = getAuthenticatedUserId();

        Order order = new Order(userId);

        var orderItems = data.items().stream().map(itemDto -> {
            Product product = productRepository.findById(itemDto.productId())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + itemDto.productId()));
            return new OrderItem(order, product, itemDto.quantity());
        }).collect(Collectors.toSet());

        order.setItems(orderItems);
        Order saved = orderRepository.save(order);

        return new OrderDTO(saved);
    }

    public List<OrderDTO> getOrdersForAuthenticatedUser() {
        Long userId = getAuthenticatedUserId();
        return orderRepository.findByUserId(userId)
                .stream()
                .map(OrderDTO::new)
                .toList();
    }

    public Optional<OrderDTO> getOrderById(long id) {
        return orderRepository.findById(id)
                .map(OrderDTO::new);
    }

    private Long getAuthenticatedUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        // ⚠️ Esto es provisorio: deberías buscar el userId real según tu UserRepository
        return 1L;
    }
}
