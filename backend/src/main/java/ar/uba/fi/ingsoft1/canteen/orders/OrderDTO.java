package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.combos.ComboDTO;

import java.util.List;

public record OrderDTO(
                long id,
                long userId,
                String time,
                String userName,
                String userSurname,
                String status,
                List<OrderItemDTO> items,
                List<ComboDTO> combos,
                List<OrderOfferDTO> offers,
                Double subtotal,
                Double total) {
        public OrderDTO(Order order) {
                this(
                                order.getId(),
                                order.getUser().getId(),
                                order.getDatetime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")),
                                order.getUser().getName(),
                                order.getUser().getSurname(),
                                order.getStatus().toString(),
                                order.getItems().stream()
                                                .map(OrderItemDTO::fromEntity)
                                                .toList(),
                                order.getCombos().stream()
                                                .map(ComboDTO::new)
                                                .toList(),
                                order.getOffers().stream()
                                                .map(offer -> OrderOfferDTO.fromOfferWithDiscount(
                                                                offer,
                                                                offer.calculateDiscount(order)))
                                                .toList(),
                                order.getSubtotal(),
                                order.getTotalAmount());
        }
}
