package ar.uba.fi.ingsoft1.canteen.promotions;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PromotionTargetId implements Serializable {
    private Long promotionId;
    private Long prodOrComboId;
}
