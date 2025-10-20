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
        Set<Long> comboIds,
        Set<Long> offerIds
) {

    public Order asOrder(
            Long userId,
            Function<Long, Product> productFinder,
            Function<Long, Combo> comboFinder,
            Function<Long, Offer> offerFinder,
            LocalDateTime dateTime
    ) {
        Order order = new Order(userId, dateTime);

        List<OrderItem> items = products.stream()
                .map(pq -> new OrderItem(
                        order,
                        productFinder.apply(pq.productId()),
                        pq.quantity()
                ))
                .collect(Collectors.toList());
        order.setItems(items);

        if (comboIds != null) {
            var combos = comboIds.stream()
                    .map(comboFinder)
                    .collect(Collectors.toList());
            order.setCombos(combos);
        }

        if (offerIds != null) {
            var offers = offerIds.stream()
                    .map(offerFinder)
                    .collect(Collectors.toList());
            order.setOffers(offers);
        }

        return order;
    }
}
