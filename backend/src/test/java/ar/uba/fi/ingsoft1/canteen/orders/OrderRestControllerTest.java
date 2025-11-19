package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.config.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderRestController.class)
class OrderRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private OrderSecurity orderSecurity;

    private OrderDTO createSampleOrderDTO(long id, String status) {
        return new OrderDTO(
                id, 1L, "10:30", "John", "Doe", status,
                Collections.emptyList(), Collections.emptyList(), Collections.emptyList(),
                500.0, 500.0);
    }

    @Test
    @WithMockUser
    void createOrder_shouldReturnCreatedOrder() throws Exception {
        OrderCreateDTO createDTO = new OrderCreateDTO(new HashSet<>(), new HashSet<>());
        OrderDTO orderDTO = createSampleOrderDTO(1L, "PENDING");

        when(orderService.createOrder(any(OrderCreateDTO.class))).thenReturn(orderDTO);

        mockMvc.perform(post("/orders")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.total").value(500.0));
    }

    @Test
    @WithMockUser
    void previewOrder_shouldReturnPreviewedOrder() throws Exception {
        OrderCreateDTO createDTO = new OrderCreateDTO(new HashSet<>(), new HashSet<>());
        OrderDTO orderDTO = createSampleOrderDTO(0L, "PENDING");

        when(orderService.previewOrder(any(OrderCreateDTO.class))).thenReturn(orderDTO);

        mockMvc.perform(post("/orders/preview")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(500.0));
    }

    @Test
    @WithMockUser
    void getOrders_withoutStatus_shouldReturnAllOrders() throws Exception {
        List<OrderDTO> orders = List.of(
                createSampleOrderDTO(1L, "PENDING"),
                createSampleOrderDTO(2L, "IN_PROGRESS"));

        when(orderService.getActiveOrders(any())).thenReturn(orders);

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser
    void getOrders_withStatus_shouldReturnFilteredOrders() throws Exception {
        List<OrderDTO> orders = List.of(
                createSampleOrderDTO(1L, "PENDING"));

        when(orderService.getActiveOrders(any())).thenReturn(orders);

        mockMvc.perform(get("/orders")
                .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getOrderById_whenExists_shouldReturnOrder() throws Exception {
        OrderDTO orderDTO = createSampleOrderDTO(1L, "PENDING");

        when(orderService.getOrderById(1L)).thenReturn(Optional.of(orderDTO));

        mockMvc.perform(get("/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getOrderById_whenNotExists_shouldReturnNotFound() throws Exception {
        when(orderService.getOrderById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/orders/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "STAFF_ACTIVE")
    void updateStatusOrder_shouldReturnUpdatedOrder() throws Exception {
        OrderUpdateDTO updateDTO = new OrderUpdateDTO(Optional.of(OrderStatus.IN_PROGRESS));
        OrderDTO orderDTO = createSampleOrderDTO(1L, "IN_PROGRESS");

        when(orderService.updateOrderStatus(eq(1L), any(OrderUpdateDTO.class)))
                .thenReturn(Optional.of(orderDTO));

        mockMvc.perform(patch("/orders/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    @WithMockUser
    void deleteOrder_whenExists_shouldReturnNoContent() throws Exception {
        when(orderService.deleteOrder(1L)).thenReturn(true);

        mockMvc.perform(delete("/orders/1/cancel")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void deleteOrder_whenNotExists_shouldReturnNotFound() throws Exception {
        when(orderService.deleteOrder(999L)).thenReturn(false);

        mockMvc.perform(delete("/orders/999/cancel")
                .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "STUDENT", username = "student@test.com")
    void getOrderHistory_shouldReturnUserOrders() throws Exception {
        List<OrderDTO> orders = List.of(
                createSampleOrderDTO(1L, "COMPLETED"),
                createSampleOrderDTO(2L, "COMPLETED"));

        when(orderService.getOrdersByUser(anyString())).thenReturn(orders);

        mockMvc.perform(get("/orders/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
