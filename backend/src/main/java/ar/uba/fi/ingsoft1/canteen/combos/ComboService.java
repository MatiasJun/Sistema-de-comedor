package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.products.Product;
import ar.uba.fi.ingsoft1.canteen.products.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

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

        Combo combo = new Combo(dto.name(), dto.description(), dto.price(), dto.available(), new HashSet<>());

        combo = comboRepository.save(combo);

        Combo finalCombo = combo;
        Set<ComboProduct> comboProducts = dto.products().stream()
                .map(pq -> {
                    Product product = productRepository.findById(pq.productId())
                            .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + pq.productId()));
                    return new ComboProduct(finalCombo, product, pq.quantity());
                })
                .collect(Collectors.toSet());

        combo.setComboProducts(comboProducts);

        combo = comboRepository.save(combo);

        return new ComboDTO(combo);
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
