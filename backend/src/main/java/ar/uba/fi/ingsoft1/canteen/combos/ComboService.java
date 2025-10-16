package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.products.ProductDTO;
import ar.uba.fi.ingsoft1.canteen.products.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ComboService {
    private final ComboRepository comboRepository;
    private final ProductRepository productRepository;



    public List<ComboDTO> getCombos() {
        return comboRepository
                .findByAvailableTrue()
                .stream()
                .map(ComboDTO::new)
                .toList();
    }

    public Optional<ComboDTO> getComboById(long id) {
        return comboRepository.findById(id).map(ComboDTO::new);
    }


    public ComboDTO createCombo(ComboCreateDTO dto) {
        Combo combo = dto.asCombo(id ->
                productRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + id))
        );
        return new ComboDTO(comboRepository.save(combo));
    }


    public Optional<ComboDTO> updateCombo(Long id, ComboUpdateDTO update) {
        return comboRepository.findById(id)
                .map(update::applyTo)
                .map(comboRepository::save)
                .map(ComboDTO::new);
    }


    public Optional<ComboDTO> setEnabled(Long id, boolean enabled) {
        return comboRepository.findById(id)
                .map(combo -> {
                    combo.setAvailable(enabled);
                    return comboRepository.save(combo);
                })
                .map(ComboDTO::new);
    }

    // utilizarlo cuando se genera el pedido para actualizar la disponibilidad de lo que se compro
    public Optional<ComboDTO> checkComboAvailable(Long id) {
        return comboRepository.findById(id)
                .map(combo -> {
                    combo.checkAvailable();
                    return comboRepository.save(combo);
                })
                .map(ComboDTO::new);
    }


}
