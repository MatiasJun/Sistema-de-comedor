package ar.uba.fi.ingsoft1.canteen.offers;


import ar.uba.fi.ingsoft1.canteen.combos.*;
import ar.uba.fi.ingsoft1.canteen.products.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional

public class OfferService {


    private final OfferRepository offerRepository;
    private final ProductRepository productRepository;
    private final ComboRepository comboRepository;



    public List<OfferDTO> getOffers() {
            return  offerRepository
                    .findByAvailableTrue()
                    .stream()
                    .map(OfferDTO::new)
                    .toList();
    }

    public Optional<OfferDTO> getOfferById(long id) {
        return offerRepository.findById(id).map(OfferDTO::new);
    }



    public OfferDTO createOffer(OfferCreateDTO dto) {
        Offer offer = dto.asOffer(id ->
                productRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + id)),
                id -> comboRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Combo no encontrado: " + id))
        );
        return new OfferDTO(offerRepository.save(offer));
    }


    public Optional<OfferDTO> updateOffer(Long id, OfferUpdateDTO update) {
        return offerRepository.findById(id)
                .map(update::applyTo)
                .map(offerRepository::save)
                .map(OfferDTO::new);
    }


    public Optional<OfferDTO> setEnabled(Long id, boolean enabled) {
        return offerRepository.findById(id)
                .map(offer -> {
                    offer.setAvailable(enabled);
                    return offerRepository.save(offer);
                })
                .map(OfferDTO::new);
    }


    // utilizarlo cuando se genera el pedido/confirma para actualizar la disponibilidad de lo que se compro
    public Optional<OfferDTO> checkOfferAvailable(Long id) {
        return offerRepository.findById(id)
                .map(offer -> {
                    offer.checkAvailable();
                    return offerRepository.save(offer);
                })
                .map(OfferDTO::new);
    }

}
