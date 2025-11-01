package ar.uba.fi.ingsoft1.canteen.config;

import ar.uba.fi.ingsoft1.canteen.combos.InsuficientProductStockException;
import ar.uba.fi.ingsoft1.canteen.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.canteen.orders.CancelInvalidStatusException;
import ar.uba.fi.ingsoft1.canteen.orders.InsufficientStockException;
import ar.uba.fi.ingsoft1.canteen.products.InsufficientIngredientStockException;
import ar.uba.fi.ingsoft1.canteen.user.InactiveStaffUserException;
import ar.uba.fi.ingsoft1.canteen.user.InvalidCredentialsException;
import ar.uba.fi.ingsoft1.canteen.user.UnverifiedUserException;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalControllerExceptionHandler {

    @ExceptionHandler(value = MethodArgumentNotValidException.class, produces = "text/plain")
    @ApiResponse(
            responseCode = "400",
            description = "Invalid arguments supplied",
            content = @Content(
                    mediaType = "text/plain",
                    schema = @Schema(implementation = String.class, example = "Validation failed because x, y, z")
            )
    )
    public ResponseEntity<String> handleMethodArgumentInvalid(MethodArgumentNotValidException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = ItemNotFoundException.class, produces = "text/plain")
    @ApiResponse(
            responseCode = "404",
            description = "Referenced entity not found",
            content = @Content(
                    mediaType = "text/plain",
                    schema = @Schema(implementation = String.class, example = "Failed to find foo with id 42")
            )
    )
    public ResponseEntity<String> handleItemNotFound(ItemNotFoundException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ApiResponse(responseCode = "403", description = "Invalid jwt access token supplied", content = @Content)
    public ResponseEntity<String> handleAccessDenied(AccessDeniedException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.FORBIDDEN);
    }


    @ExceptionHandler(UnverifiedUserException.class)
    @ApiResponse(responseCode = "403", description = "User has not verified their email", content = @Content)
    public ResponseEntity<Map<String, String>> handleUnverifiedUser(UnverifiedUserException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    @ApiResponse(responseCode = "403", description = "Invalid credentials", content = @Content)
    public ResponseEntity<Map<String, String>> handleInvalidCredentials(InvalidCredentialsException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(InactiveStaffUserException.class)
    @ApiResponse(responseCode = "403", description = "User has no access", content = @Content)
    public ResponseEntity<Map<String, String>> handleInactiveStaffUser(InactiveStaffUserException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(CancelInvalidStatusException.class)
    @ApiResponse(responseCode = "403", description = "invalid cancel status", content = @Content)
    public ResponseEntity<Map<String, String>> handleInvalidCancelStatus(CancelInvalidStatusException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", ex.getMessage()));
    }



    @ExceptionHandler(InsufficientStockException.class)
    @ApiResponse(responseCode = "403", description = "insufficient stock", content = @Content)
    public ResponseEntity<Map<String, String>> handleInsuffientStock(InsufficientStockException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", ex.getMessage()));
    }


    @ExceptionHandler(InsufficientIngredientStockException.class)
    @ApiResponse(responseCode = "403", description = "insufficient stock", content = @Content)
    public ResponseEntity<Map<String, String>> handleIngredientStock(InsufficientIngredientStockException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", ex.getMessage()));
    }


    @ExceptionHandler(InsuficientProductStockException.class)
    @ApiResponse(responseCode = "403", description = "insufficient stock", content = @Content)
    public ResponseEntity<Map<String, String>> handleProductStock(InsuficientProductStockException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", ex.getMessage()));
    }

}