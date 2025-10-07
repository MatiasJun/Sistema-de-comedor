package ar.uba.fi.ingsoft1.canteen.offers;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OfferProductId implements Serializable {
    private Long promotionId;
    private Long productId;
}
