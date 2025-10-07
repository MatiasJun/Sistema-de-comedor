package ar.uba.fi.ingsoft1.canteen.promotions;


import java.util.Set;
import java.util.stream.Collectors;

record PromotionDTO (    long id,
    String name,
    String description,
    float price,
    boolean available,
    Set<QuantityDTO> products,
    Set<QuantityDTO> combos
){
    public PromotionDTO(Promotion promotion) {
        this(
                promotion.getId(),
                promotion.getName(),
                promotion.getDescription(),
                promotion.getPrice(),
                promotion.isAvailable(),
                promotion.getPromotionProducts().stream()
                        .map(pp -> new QuantityDTO(pp.getId().getProdOrComboId(), pp.getQuantity()))
                        .collect(Collectors.toSet()),
                promotion.getPromotionProducts().stream()
                        .map(pp -> new QuantityDTO(pp.getId().getProdOrComboId(), pp.getQuantity()))
                        .collect(Collectors.toSet())
        );
    }
}
