package ar.uba.fi.ingsoft1.canteen.orders;

import java.util.Optional;

public record OrderSearchDTO(
        Optional<Long> userId
) {
}
