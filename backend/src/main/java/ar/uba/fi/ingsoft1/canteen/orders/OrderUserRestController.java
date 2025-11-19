package ar.uba.fi.ingsoft1.canteen.orders;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/users/{userId}/orders")
@Tag(name = "5 - User Orders")
public class OrderUserRestController {

    private final OrderService orderService;

    public OrderUserRestController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping(produces = "application/json")
    @Operation(summary = "Get all orders of a user (history + active)")
    @ApiResponse(responseCode = "200", description = "Orders returned")
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    public ResponseEntity<List<OrderResponseDTO>> getUserOrders(@PathVariable Long userId) {
        List<OrderResponseDTO> orders = orderService.getUserOrders(userId);
        if (orders == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(orders);
    }

    @GetMapping(value = "/active", produces = "application/json")
    @Operation(summary = "Get active (non completed) orders of a user")
    @ApiResponse(responseCode = "200", description = "Active orders returned")
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    public ResponseEntity<List<OrderResponseDTO>> getActiveUserOrders(@PathVariable Long userId) {
        List<OrderResponseDTO> orders = orderService.getActiveUserOrders(userId);
        if (orders == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(orders);
    }

    @GetMapping(value = "/{orderId}", produces = "application/json")
    @Operation(summary = "Get detailed info of a single order belonging to the user")
    @ApiResponse(responseCode = "200", description = "Order returned")
    @ApiResponse(responseCode = "404", description = "Order not found or does not belong to user", content = @Content)
    public ResponseEntity<OrderResponseDTO> getOrderDetails(
            @PathVariable Long userId,
            @PathVariable Long orderId) {
        return orderService.getOrderDetailsForUser(userId, orderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}
