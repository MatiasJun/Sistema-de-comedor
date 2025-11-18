package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.combos.ComboDTO;
import ar.uba.fi.ingsoft1.canteen.offers.OfferDTO;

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
                List<OfferDTO> offers) {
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
                                                .map(OfferDTO::new)
                                                .toList());
        }
}
