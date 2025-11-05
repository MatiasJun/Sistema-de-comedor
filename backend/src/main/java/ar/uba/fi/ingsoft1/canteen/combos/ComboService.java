package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.products.ProductRepository;
import ar.uba.fi.ingsoft1.canteen.products.Status;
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
        return comboRepository.findAll().stream()
                .filter(combo -> combo.getStatus() == Status.HABILITADO)
                .map(ComboDTO::new)
                .toList();
    }

    public List<ComboDTO> getAllCombos() {
        return comboRepository.findAll().stream()
                .map(ComboDTO::new)
                .toList();
    }

    public Optional<ComboDTO> getComboById(long id) {
        return comboRepository.findById(id).map(ComboDTO::new);
    }

    public ComboDTO createCombo(ComboCreateDTO dto) {
        Combo combo = dto.asCombo(productId ->
                productRepository.findById(productId)
                        .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + productId))
        );

        // por defecto, los combos nuevos están habilitados
        combo.setStatus(Status.HABILITADO);

        combo = comboRepository.save(combo);
        return new ComboDTO(combo);
    }

    public Optional<ComboDTO> updateCombo(Long id, ComboUpdateDTO update) {
        return comboRepository.findById(id)
                .map(update::applyTo)
                .map(comboRepository::save)
                .map(ComboDTO::new);
    }

    public Optional<ComboDTO> setStatus(Long id, Status status) {
        return comboRepository.findById(id)
                .map(combo -> {
                    combo.setStatus(status);
                    combo.setAvailable(status == Status.HABILITADO);
                    return comboRepository.save(combo);
                })
                .map(ComboDTO::new);
    }

    public Optional<ComboDTO> setEnabled(Long id, boolean enabled) {
        return setStatus(id, enabled ? Status.HABILITADO : Status.DESHABILITADO);
    }

    // Para validar disponibilidad de combo al confirmar pedido
    public Optional<ComboDTO> checkComboAvailable(Long id) {
        return comboRepository.findById(id)
                .map(combo -> {
                    combo.checkAvailable();
                    return comboRepository.save(combo);
                })
                .map(ComboDTO::new);
    }
}
