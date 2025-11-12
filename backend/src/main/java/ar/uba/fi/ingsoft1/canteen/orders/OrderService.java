package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.canteen.products.Product;
import ar.uba.fi.ingsoft1.canteen.products.ProductRepository;
import ar.uba.fi.ingsoft1.canteen.user.User;
import ar.uba.fi.ingsoft1.canteen.user.UserRepository;
import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import ar.uba.fi.ingsoft1.canteen.combos.ComboRepository;
import ar.uba.fi.ingsoft1.canteen.offers.Offer;
import ar.uba.fi.ingsoft1.canteen.offers.OfferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ComboRepository comboRepository;
    private final OfferRepository offerRepository;

    public OrderDTO createOrder(OrderCreateDTO data) {
        Long userId = getAuthenticatedUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InsufficientStockException("Usuario no encontrado: " + userId));

        Order order = data.asOrder(
                userId,
                productId ->
                        productRepository.findById(productId)
                                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + productId)),
                comboId ->
                        comboRepository.findById(comboId)
                                .orElseThrow(() -> new IllegalArgumentException("Combo no encontrado: " + comboId)),
                offerId ->
                        offerRepository.findById(offerId)
                                .orElseThrow(() -> new IllegalArgumentException("Oferta no encontrada: " + offerId)),
                LocalDateTime.now()
        );
        order.setUser(user);

// Descontar stock de productos individuales
        order.getItems().forEach(item -> {
            Product product = item.getProduct();
            int quantity = item.getQuantity();

            if (product.getAvailableStock() < quantity) {
                throw new IllegalStateException(
                        "Stock insuficiente para el producto: " + product.getName()
                );
            }
            product.useIngredients(quantity); // descuenta ingredientes asociados
            productRepository.save(product);
        });


// Descontar stock del productos que forman parte de combos
        order.getComboItems().forEach(orderComboItem -> {
            Combo combo = orderComboItem.getCombo();
            combo.useProducts();
            comboRepository.save(combo);
        });



// Descontar stock de productos que forman parte de ofertas
        order.getOfferItems().forEach(orderOfferItem -> {
            Offer offer = orderOfferItem.getOffer();

            offer.getOfferProducts().forEach(offerProduct -> {
                Product product = offerProduct.getProduct();
                int quantity = offerProduct.getQuantity() * orderOfferItem.getQuantity();

                if (product.getAvailableStock() < quantity) {
                    throw new InsufficientStockException(
                            "Stock insuficiente para el producto en oferta: " + product.getName()
                    );
                }

                product.useIngredients(quantity);
                productRepository.save(product);
            });

            offer.getOfferCombos().forEach(offerCombo -> {
                Combo combo = offerCombo.getCombo();
                combo.getComboProducts().forEach(comboProduct -> {
                    Product product = comboProduct.getProduct();
                    int quantity = comboProduct.getQuantity() * orderOfferItem.getQuantity();

                    if (product.getAvailableStock() < quantity) {
                        throw new InsufficientStockException(
                                "Stock insuficiente para el producto en combo dentro de oferta: " + product.getName()
                        );
                    }

                    product.useIngredients(quantity);
                    productRepository.save(product);
                });
            });
        });

        Order saved = orderRepository.save(order);
        return new OrderDTO(saved);
    }


    public List<OrderDTO> getActiveOrders(Optional<OrderStatus> status) {
        return status
                .map(orderRepository::findByStatus)
                .orElseGet(orderRepository::findAll)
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

        JwtUserDetails userDetails = (JwtUserDetails) auth.getPrincipal();
        String mail =  userDetails.username();

        return userRepository.findByMail(mail)
                .map(User::getId)
                .orElseThrow(() -> new IllegalStateException(
                        "No se encontró el usuario autenticado con el mail: " + mail));
    }

    public Optional<OrderDTO> updateOrderStatus(Long id, OrderUpdateDTO update) {
        return orderRepository.findById(id)
                .map(update::applyTo)
                .map(orderRepository::save)
                .map(OrderDTO::new);
    }

    // refactorizar cuando las ofertas esten listas
    public boolean deleteOrder(Long id) {
        return orderRepository.findById(id)
                .map(order -> {


                    if(order.getStatus() != OrderStatus.PENDING){
                        throw new CancelInvalidStatusException("lo sentimos, solo puedes cancelar un pedido antes de la preparacion");
                    }


                    order.getItems().forEach(item -> {
                        Product product = item.getProduct();
                        product.restoreIngredients(item.getQuantity());
                        productRepository.save(product);
                    });


                    order.getComboItems().forEach(orderComboItem -> {
                        Combo combo = orderComboItem.getCombo();
                        combo.restoreProducts();
                        combo.getComboProducts().forEach(comboProduct -> {
                            Product product = comboProduct.getProduct();
                            productRepository.save(product);
                        });
                    });



                    // esto habria que sacarlo cuando se hagan las ofertas
                    order.getOfferItems().forEach(orderOfferItem -> {
                        Offer offer = orderOfferItem.getOffer();

                        offer.getOfferProducts().forEach(offerProduct -> {
                            Product product = offerProduct.getProduct();
                            int quantity = offerProduct.getQuantity() * orderOfferItem.getQuantity();
                            product.restoreIngredients(quantity);
                            productRepository.save(product);
                        });

                        offer.getOfferCombos().forEach(offerCombo -> {
                            Combo combo = offerCombo.getCombo();
                            combo.restoreProducts();
                            combo.getComboProducts().forEach(comboProduct -> {
                                Product product = comboProduct.getProduct();
                                productRepository.save(product);
                            });
                        });
                    });

                    orderRepository.delete(order);
                    return true;
                })
                .orElse(false);
    }

    public List<OrderResponseDTO> getUserOrders(Long userId) {
        return orderRepository.findByUserId(userId)
                .stream()
                .map(OrderResponseDTO::fromEntity)
                .toList();
    }

    public List<OrderResponseDTO> getActiveUserOrders(Long userId) {
        return orderRepository.findByUserIdAndStatusNot(userId, OrderStatus.COMPLETED)
                .stream()
                .map(OrderResponseDTO::fromEntity)
                .toList();
    }

    public Optional<OrderResponseDTO> getOrderDetailsForUser(Long userId, Long orderId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .map(OrderResponseDTO::fromEntity);
    }

    public List<OrderDTO> getOrdersByUser(String userEmail) {
        User user = userRepository.findByMail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + userEmail));

        return orderRepository.findByUserOrderByHourDesc(user)
                .stream()
                .map(OrderDTO::new)
                .toList();
    }

}
