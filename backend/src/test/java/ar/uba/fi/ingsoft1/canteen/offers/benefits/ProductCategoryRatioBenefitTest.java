package ar.uba.fi.ingsoft1.canteen.offers.benefits;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import ar.uba.fi.ingsoft1.canteen.orders.OrderItem;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductCategoryRatioBenefitTest {

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order(1L, LocalDateTime.now());
    }

    @Test
    void shouldCalculateDiscountFor2x1Promotion() {
        // Given: 2x1 promotion (take 2, pay 1) on "pizza" category
        ProductCategoryRatioBenefit benefit = new ProductCategoryRatioBenefit("pizza", 2, 1);

        // When: order has 2 pizzas at $5000 each
        Product pizza = createProduct(1L, "pizza", 5000.0f);
        order.setItems(List.of(new OrderItem(order, pizza, 2)));

        // Then: discount should be $5000 (1 free pizza)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(5000.0f, discount, 0.01f);
    }

    @Test
    void shouldCalculateDiscountFor3x2Promotion() {
        // Given: 3x2 promotion (take 3, pay 2) on "pizza" category
        ProductCategoryRatioBenefit benefit = new ProductCategoryRatioBenefit("pizza", 3, 2);

        // When: order has 3 pizzas at $6000 each
        Product pizza = createProduct(1L, "pizza", 6000.0f);
        order.setItems(List.of(new OrderItem(order, pizza, 3)));

        // Then: discount should be $6000 (1 free pizza)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(6000.0f, discount, 0.01f);
    }

    @Test
    void shouldHandleMultipleCompleteGroups() {
        // Given: 2x1 promotion on "pizza"
        ProductCategoryRatioBenefit benefit = new ProductCategoryRatioBenefit("pizza", 2, 1);

        // When: order has 4 pizzas (2 complete groups)
        Product pizza = createProduct(1L, "pizza", 5000.0f);
        order.setItems(List.of(new OrderItem(order, pizza, 4)));

        // Then: discount should be $10000 (2 free pizzas)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(10000.0f, discount, 0.01f);
    }

    @Test
    void shouldIgnoreRemainderItems() {
        // Given: 3x2 promotion on "pizza"
        ProductCategoryRatioBenefit benefit = new ProductCategoryRatioBenefit("pizza", 3, 2);

        // When: order has 7 pizzas (2 complete groups + 1 remainder)
        Product pizza = createProduct(1L, "pizza", 5000.0f);
        order.setItems(List.of(new OrderItem(order, pizza, 7)));

        // Then: discount should be $10000 (2 groups × 1 free pizza each)
        // Remainder item (1 pizza) doesn't get discount
        Float discount = benefit.calculateDiscount(order);
        assertEquals(10000.0f, discount, 0.01f);
    }

    @Test
    void shouldReturnZeroWhenInsufficientQuantity() {
        // Given: 3x2 promotion on "pizza"
        ProductCategoryRatioBenefit benefit = new ProductCategoryRatioBenefit("pizza", 3, 2);

        // When: order has only 2 pizzas (not enough for a complete group)
        Product pizza = createProduct(1L, "pizza", 5000.0f);
        order.setItems(List.of(new OrderItem(order, pizza, 2)));

        // Then: discount should be $0 (no complete groups)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(0.0f, discount, 0.01f);
    }

    @Test
    void shouldCalculateDiscountPerProductIdSeparately() {
        // Given: 2x1 promotion on "pizza" category
        ProductCategoryRatioBenefit benefit = new ProductCategoryRatioBenefit("pizza", 2, 1);

        // When: order has 3 cheese pizzas and 2 onion pizzas (different IDs)
        Product cheesePizza = createProduct(1L, "pizza", 5000.0f);
        Product onionPizza = createProduct(2L, "pizza", 6000.0f);

        order.setItems(List.of(
                new OrderItem(order, cheesePizza, 3), // 1 complete group (2x1) = $5000 discount
                new OrderItem(order, onionPizza, 2) // 1 complete group (2x1) = $6000 discount
        ));

        // Then: total discount should be $11000
        // - Cheese: 3 pizzas → 1 group (2x1) → $5000 discount
        // - Onion: 2 pizzas → 1 group (2x1) → $6000 discount
        Float discount = benefit.calculateDiscount(order);
        assertEquals(11000.0f, discount, 0.01f);
    }

    @Test
    void shouldNotApplyDiscountAcrossDifferentProducts() {
        // Given: 3x2 promotion on "pizza"
        ProductCategoryRatioBenefit benefit = new ProductCategoryRatioBenefit("pizza", 3, 2);

        // When: order has 2 cheese pizzas + 1 onion pizza (same category, different
        // products)
        Product cheesePizza = createProduct(1L, "pizza", 5000.0f);
        Product onionPizza = createProduct(2L, "pizza", 6000.0f);

        order.setItems(List.of(
                new OrderItem(order, cheesePizza, 2), // Not enough for a group
                new OrderItem(order, onionPizza, 1) // Not enough for a group
        ));

        // Then: no discount (each product evaluated separately)
        Float discount = benefit.calculateDiscount(order);
        assertEquals(0.0f, discount, 0.01f);
    }

    @Test
    void shouldIgnoreOtherCategories() {
        // Given: 2x1 promotion on "pizza"
        ProductCategoryRatioBenefit benefit = new ProductCategoryRatioBenefit("pizza", 2, 1);

        // When: order has pizzas and sandwiches
        Product pizza = createProduct(1L, "pizza", 5000.0f);
        Product sandwich = createProduct(2L, "sandwich", 3000.0f);

        order.setItems(List.of(
                new OrderItem(order, pizza, 2), // Eligible: $5000 discount
                new OrderItem(order, sandwich, 10) // Different category, ignored
        ));

        // Then: only pizza discount applies
        Float discount = benefit.calculateDiscount(order);
        assertEquals(5000.0f, discount, 0.01f);
    }

    @Test
    void shouldReturnZeroWhenCategoryNotInOrder() {
        // Given: 2x1 promotion on "pizza"
        ProductCategoryRatioBenefit benefit = new ProductCategoryRatioBenefit("pizza", 2, 1);

        // When: order has no pizzas
        Product sandwich = createProduct(1L, "sandwich", 3000.0f);
        order.setItems(List.of(new OrderItem(order, sandwich, 5)));

        // Then: discount should be $0
        Float discount = benefit.calculateDiscount(order);
        assertEquals(0.0f, discount, 0.01f);
    }

    @Test
    void shouldHandle4x3Promotion() {
        // Given: 4x3 promotion (buy 4, pay 3)
        ProductCategoryRatioBenefit benefit = new ProductCategoryRatioBenefit("pizza", 4, 3);

        // When: order has 8 pizzas
        Product pizza = createProduct(1L, "pizza", 5000.0f);
        order.setItems(List.of(new OrderItem(order, pizza, 8)));

        // Then: 2 complete groups × 1 free pizza = $10000 discount
        Float discount = benefit.calculateDiscount(order);
        assertEquals(10000.0f, discount, 0.01f);
    }

    @Test
    void shouldReturnCorrectProperties() {
        // Given
        ProductCategoryRatioBenefit benefit = new ProductCategoryRatioBenefit("pizza", 3, 2);

        // Then
        assertEquals("pizza", benefit.getProductCategory());
        assertEquals(3, benefit.getTake());
        assertEquals(2, benefit.getPay());
    }

    private Product createProduct(Long id, String category, Float price) {
        Product product = new Product();
        product.setId(id);
        product.setCategory(category);
        product.setPrice(price);
        return product;
    }
}
