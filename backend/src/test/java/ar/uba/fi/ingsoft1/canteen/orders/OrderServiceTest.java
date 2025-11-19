package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.combos.ComboRepository;
import ar.uba.fi.ingsoft1.canteen.offers.OfferRepository;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import ar.uba.fi.ingsoft1.canteen.products.ProductRepository;
import ar.uba.fi.ingsoft1.canteen.user.Gender;
import ar.uba.fi.ingsoft1.canteen.user.Role;
import ar.uba.fi.ingsoft1.canteen.user.User;
import ar.uba.fi.ingsoft1.canteen.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ComboRepository comboRepository;

    @Mock
    private OfferRepository offerRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void getActiveOrders_withoutStatus_shouldReturnAllOrders() {
        User user = new User("john@example.com", "John", "Doe", "password", "123 Main St", 25, Gender.MALE,
                Role.STUDENT);
        user.setId(1L);
        Order order = new Order(1L, LocalDateTime.now());
        order.setId(1L);
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        when(orderRepository.findAll()).thenReturn(List.of(order));

        List<OrderDTO> result = orderService.getActiveOrders(Optional.empty());

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(orderRepository).findAll();
        verify(orderRepository, never()).findByStatus(any());
    }

    @Test
    void getActiveOrders_withStatus_shouldReturnFilteredOrders() {
        User user = new User("john@example.com", "John", "Doe", "password", "123 Main St", 25, Gender.MALE,
                Role.STUDENT);
        user.setId(1L);
        Order order = new Order(1L, LocalDateTime.now());
        order.setId(1L);
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        when(orderRepository.findByStatus(OrderStatus.PENDING)).thenReturn(List.of(order));

        List<OrderDTO> result = orderService.getActiveOrders(Optional.of(OrderStatus.PENDING));

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(orderRepository).findByStatus(OrderStatus.PENDING);
        verify(orderRepository, never()).findAll();
    }

    @Test
    void getOrderById_whenExists_shouldReturnOrder() {
        User user = new User("john@example.com", "John", "Doe", "password", "123 Main St", 25, Gender.MALE,
                Role.STUDENT);
        user.setId(1L);
        Order order = new Order(1L, LocalDateTime.now());
        order.setId(1L);
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        Optional<OrderDTO> result = orderService.getOrderById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().id());
        verify(orderRepository).findById(1L);
    }

    @Test
    void getOrderById_whenNotExists_shouldReturnEmpty() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<OrderDTO> result = orderService.getOrderById(999L);

        assertFalse(result.isPresent());
        verify(orderRepository).findById(999L);
    }

    @Test
    void updateOrderStatus_whenExists_shouldUpdateAndReturn() {
        User user = new User("john@example.com", "John", "Doe", "password", "123 Main St", 25, Gender.MALE,
                Role.STUDENT);
        user.setId(1L);
        Order order = new Order(1L, LocalDateTime.now());
        order.setId(1L);
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        OrderUpdateDTO updateDTO = new OrderUpdateDTO(Optional.of(OrderStatus.IN_PROGRESS));

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        Optional<OrderDTO> result = orderService.updateOrderStatus(1L, updateDTO);

        assertTrue(result.isPresent());
        assertEquals(OrderStatus.IN_PROGRESS, order.getStatus());
        verify(orderRepository).findById(1L);
        verify(orderRepository).save(order);
    }

    @Test
    void updateOrderStatus_whenNotExists_shouldReturnEmpty() {
        OrderUpdateDTO updateDTO = new OrderUpdateDTO(Optional.of(OrderStatus.IN_PROGRESS));

        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<OrderDTO> result = orderService.updateOrderStatus(999L, updateDTO);

        assertFalse(result.isPresent());
        verify(orderRepository).findById(999L);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void deleteOrder_whenPendingOrder_shouldDeleteAndRestoreStock() {
        User user = new User("john@example.com", "John", "Doe", "password", "123 Main St", 25, Gender.MALE,
                Role.STUDENT);
        user.setId(1L);

        Product product = new Product("Pizza", "Delicious", "Food", 500.0f, new java.util.HashSet<>(), true);
        product.setId(1L);

        Order order = new Order(1L, LocalDateTime.now());
        order.setId(1L);
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        OrderItem orderItem = new OrderItem(order, product, 2);
        order.setItems(List.of(orderItem));
        order.setComboItems(Collections.emptyList());

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        boolean result = orderService.deleteOrder(1L);

        assertTrue(result);
        verify(orderRepository).findById(1L);
        verify(productRepository).save(product);
        verify(orderRepository).delete(order);
    }

    @Test
    void deleteOrder_whenNotPending_shouldThrowException() {
        User user = new User("john@example.com", "John", "Doe", "password", "123 Main St", 25, Gender.MALE,
                Role.STUDENT);
        user.setId(1L);

        Order order = new Order(1L, LocalDateTime.now());
        order.setId(1L);
        order.setUser(user);
        order.setStatus(OrderStatus.IN_PROGRESS);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(CancelInvalidStatusException.class, () -> orderService.deleteOrder(1L));
        verify(orderRepository).findById(1L);
        verify(orderRepository, never()).delete(any());
    }

    @Test
    void deleteOrder_whenNotExists_shouldReturnFalse() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        boolean result = orderService.deleteOrder(999L);

        assertFalse(result);
        verify(orderRepository).findById(999L);
        verify(orderRepository, never()).delete(any());
    }

    @Test
    void getUserOrders_shouldReturnUserOrders() {
        User user = new User("john@example.com", "John", "Doe", "password", "123 Main St", 25, Gender.MALE,
                Role.STUDENT);
        user.setId(1L);

        Order order = new Order(1L, LocalDateTime.now());
        order.setId(1L);
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        when(orderRepository.findByUserId(1L)).thenReturn(List.of(order));

        List<OrderResponseDTO> result = orderService.getUserOrders(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(orderRepository).findByUserId(1L);
    }

    @Test
    void getActiveUserOrders_shouldReturnNonCompletedOrders() {
        User user = new User("john@example.com", "John", "Doe", "password", "123 Main St", 25, Gender.MALE,
                Role.STUDENT);
        user.setId(1L);

        Order order = new Order(1L, LocalDateTime.now());
        order.setId(1L);
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        when(orderRepository.findByUserIdAndStatusNot(1L, OrderStatus.COMPLETED))
                .thenReturn(List.of(order));

        List<OrderResponseDTO> result = orderService.getActiveUserOrders(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(orderRepository).findByUserIdAndStatusNot(1L, OrderStatus.COMPLETED);
    }

    @Test
    void getOrderDetailsForUser_whenExists_shouldReturnOrder() {
        User user = new User("john@example.com", "John", "Doe", "password", "123 Main St", 25, Gender.MALE,
                Role.STUDENT);
        user.setId(1L);

        Order order = new Order(1L, LocalDateTime.now());
        order.setId(1L);
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        when(orderRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(order));

        Optional<OrderResponseDTO> result = orderService.getOrderDetailsForUser(1L, 1L);

        assertTrue(result.isPresent());
        verify(orderRepository).findByIdAndUserId(1L, 1L);
    }

    @Test
    void getOrderDetailsForUser_whenNotExists_shouldReturnEmpty() {
        when(orderRepository.findByIdAndUserId(999L, 1L)).thenReturn(Optional.empty());

        Optional<OrderResponseDTO> result = orderService.getOrderDetailsForUser(1L, 999L);

        assertFalse(result.isPresent());
        verify(orderRepository).findByIdAndUserId(999L, 1L);
    }

    @Test
    void getOrdersByUser_whenUserExists_shouldReturnOrders() {
        User user = new User("john@example.com", "John", "Doe", "password", "123 Main St", 25, Gender.MALE,
                Role.STUDENT);
        user.setId(1L);

        Order order = new Order(1L, LocalDateTime.now());
        order.setId(1L);
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        when(userRepository.findByMail("john@example.com")).thenReturn(Optional.of(user));
        when(orderRepository.findByUserOrderByDatetimeDesc(user)).thenReturn(List.of(order));

        List<OrderDTO> result = orderService.getOrdersByUser("john@example.com");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userRepository).findByMail("john@example.com");
        verify(orderRepository).findByUserOrderByDatetimeDesc(user);
    }

    @Test
    void getOrdersByUser_whenUserNotExists_shouldThrowException() {
        when(userRepository.findByMail("nonexistent@example.com")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> orderService.getOrdersByUser("nonexistent@example.com"));
        verify(userRepository).findByMail("nonexistent@example.com");
        verify(orderRepository, never()).findByUserOrderByDatetimeDesc(any());
    }
}
