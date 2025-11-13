    package ar.uba.fi.ingsoft1.canteen.orders;

    import ar.uba.fi.ingsoft1.canteen.config.security.JwtUserDetails;
    import io.swagger.v3.oas.annotations.Operation;
    import io.swagger.v3.oas.annotations.tags.Tag;
    import lombok.NonNull;
    import lombok.RequiredArgsConstructor;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.security.access.prepost.PreAuthorize;
    import org.springframework.validation.annotation.Validated;
    import org.springframework.web.bind.annotation.*;
    import org.springframework.security.core.Authentication;

    import java.util.List;
    import java.util.Optional;

    @RestController
    @RequestMapping("/orders")
    @Validated
    @RequiredArgsConstructor
    @Tag(name = "Orders")
    public class OrderRestController {

        private final OrderService orderService;

        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        @PreAuthorize("isAuthenticated()")
        @Operation(summary = "Create new order")
        public OrderDTO createOrder(
                @NonNull @RequestBody OrderCreateDTO data
        ) {
            return orderService.createOrder(data);
        }

        @GetMapping
        @PreAuthorize("isAuthenticated()")
        @Operation(summary = "Get all active orders. Filter by status")
        public List<OrderDTO> getOrders(@RequestParam(required = false) OrderStatus status) {
            return orderService.getActiveOrders(Optional.ofNullable(status));
        }

        @GetMapping("/{id}")
        @PreAuthorize("hasAnyAuthority('STAFF_ACTIVE', 'ADMIN') or @orderSecurity.isOwner(authentication, #id)")
        @Operation(summary = "Get order by id")
        public ResponseEntity<OrderDTO> getOrderById(@PathVariable long id) {
            Optional<OrderDTO> order = orderService.getOrderById(id);
            return order.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        }


        @PatchMapping("/{id}")
        @PreAuthorize("hasAnyAuthority('STAFF_ACTIVE', 'ADMIN')")
        @Operation(summary = "Update status order")
        public Optional<OrderDTO> updateStatusOrder(
                @PathVariable Long id,
                @NonNull @RequestBody OrderUpdateDTO data
        ) {
            return orderService.updateOrderStatus(id, data);
        }


        @DeleteMapping("/{id}/cancel")
        @PreAuthorize("isAuthenticated()")
        @Operation(summary = "Cancel (delete) order and restore stock")
        public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
            boolean deleted = orderService.deleteOrder(id);
            return deleted
                    ? ResponseEntity.noContent().build()
                    : ResponseEntity.notFound().build();
        }

        @GetMapping("/history")
        @PreAuthorize("hasAuthority('STUDENT')")
        @Operation(summary = "Obtain order history for the authenticated student")
        public ResponseEntity<List<OrderDTO>> getOrderHistory(Authentication authentication) {
            Object principal = authentication.getPrincipal();

            String userEmail;
            if (principal instanceof JwtUserDetails userDetails) {
                userEmail = userDetails.username();
            } else {
                userEmail = authentication.getName();
            }

            List<OrderDTO> history = orderService.getOrdersByUser(userEmail);
            return ResponseEntity.ok(history);
        }


    }
