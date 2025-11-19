package ar.uba.fi.ingsoft1.canteen.config;

import ar.uba.fi.ingsoft1.canteen.combos.InsuficientProductStockException;
import ar.uba.fi.ingsoft1.canteen.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.canteen.orders.CancelInvalidStatusException;
import ar.uba.fi.ingsoft1.canteen.orders.InsufficientStockException;
import ar.uba.fi.ingsoft1.canteen.products.InsufficientIngredientStockException;
import ar.uba.fi.ingsoft1.canteen.user.InactiveStaffUserException;
import ar.uba.fi.ingsoft1.canteen.user.InvalidCredentialsException;
import ar.uba.fi.ingsoft1.canteen.user.UnverifiedUserException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalControllerExceptionHandlerTest {

    private GlobalControllerExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalControllerExceptionHandler();
    }

    @Test
    void handleMethodArgumentInvalid_shouldReturnBadRequest() {
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        when(exception.getMessage()).thenReturn("Validation error");

        ResponseEntity<String> response = exceptionHandler.handleMethodArgumentInvalid(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Validation error", response.getBody());
    }

    @Test
    void handleItemNotFound_shouldReturnNotFound() {
        ItemNotFoundException exception = new ItemNotFoundException("Product", 42L);

        ResponseEntity<String> response = exceptionHandler.handleItemNotFound(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Failed to find Product with id 42", response.getBody());
    }

    @Test
    void handleAccessDenied_shouldReturnForbidden() {
        AccessDeniedException exception = new AccessDeniedException("Access denied");

        ResponseEntity<String> response = exceptionHandler.handleAccessDenied(exception);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("Access denied", response.getBody());
    }

    @Test
    void handleUnverifiedUser_shouldReturnForbiddenWithErrorMap() {
        UnverifiedUserException exception = new UnverifiedUserException("User not verified");

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleUnverifiedUser(exception);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("User not verified", response.getBody().get("error"));
    }

    @Test
    void handleInvalidCredentials_shouldReturnForbiddenWithErrorMap() {
        InvalidCredentialsException exception = new InvalidCredentialsException("Invalid credentials");

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleInvalidCredentials(exception);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Invalid credentials", response.getBody().get("error"));
    }

    @Test
    void handleInactiveStaffUser_shouldReturnForbiddenWithErrorMap() {
        InactiveStaffUserException exception = new InactiveStaffUserException("Staff user inactive");

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleInactiveStaffUser(exception);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Staff user inactive", response.getBody().get("error"));
    }

    @Test
    void handleInvalidCancelStatus_shouldReturnForbiddenWithErrorMap() {
        CancelInvalidStatusException exception = new CancelInvalidStatusException("Invalid cancel status");

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleInvalidCancelStatus(exception);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Invalid cancel status", response.getBody().get("error"));
    }

    @Test
    void handleInsuffientStock_shouldReturnForbiddenWithErrorMap() {
        InsufficientStockException exception = new InsufficientStockException("Insufficient stock");

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleInsuffientStock(exception);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Insufficient stock", response.getBody().get("error"));
    }

    @Test
    void handleIngredientStock_shouldReturnForbiddenWithErrorMap() {
        InsufficientIngredientStockException exception = new InsufficientIngredientStockException(
                "Insufficient ingredient stock");

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleIngredientStock(exception);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Insufficient ingredient stock", response.getBody().get("error"));
    }

    @Test
    void handleProductStock_shouldReturnForbiddenWithErrorMap() {
        InsuficientProductStockException exception = new InsuficientProductStockException("Insufficient product stock");

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleProductStock(exception);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Insufficient product stock", response.getBody().get("error"));
    }
}
