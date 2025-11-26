package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import ar.uba.fi.ingsoft1.canteen.offers.Offer;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public record OrderCreateDTO(
                @NotNull Set<ProductQuantityDTO> products,
                Set<ComboQuantityDTO> combos) {

        public Order asOrder(
                        Long userId,
                        ar.uba.fi.ingsoft1.canteen.user.User user,
                        Function<Long, Product> productFinder,
                        Function<Long, Combo> comboFinder,
                        List<Offer> availableOffers,
                        LocalDateTime dateTime) {
                Order order = new Order(userId, dateTime);
                order.setUser(user);

                // 🧾 Productos
                List<OrderItem> items = products.stream()
                                .map(pq -> new OrderItem(
                                                order,
                                                productFinder.apply(pq.productId()),
                                                pq.quantity()))
                                .collect(Collectors.toList());
                order.setItems(items);

                // 🧃 Combos
                if (combos != null) {
                        var comboItems = combos.stream()
                                        .map(cq -> new OrderComboItem(
                                                        order,
                                                        comboFinder.apply(cq.comboId()),
                                                        cq.quantity()))
                                        .collect(Collectors.toList());
                        order.setComboItems(comboItems);
                }

                var offerItems = availableOffers.stream()
                                .filter(offer -> offer.doesApplyToOrder(order))
                                .map(offer -> new OrderOfferItem(
                                                order,
                                                offer))
                                .collect(Collectors.toList());
                order.setOfferItems(offerItems);

                return order;
        }
}
