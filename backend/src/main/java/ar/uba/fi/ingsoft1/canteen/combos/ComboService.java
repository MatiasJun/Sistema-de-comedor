package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.products.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ComboService {
    private final ComboRepository comboRepository;
    private final ProductRepository productRepository;

    public ComboDTO createCombo(ComboCreateDTO dto) {
        Combo combo = dto.asCombo(id ->
                productRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + id))
        );
        return new ComboDTO(comboRepository.save(combo));
    }
}
