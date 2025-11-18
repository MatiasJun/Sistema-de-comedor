package ar.uba.fi.ingsoft1.canteen.offers;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional

public class OfferService {

    private final OfferRepository offerRepository;

    public List<Offer> getOffers() {
        return offerRepository.findAll();
    }

    public List<Offer> getAvailableOffers() {
        return offerRepository
                .findByAvailableTrue();
    }

    public Optional<OfferDTO> getOfferById(long id) {
        return offerRepository.findById(id).map(OfferDTO::new);
    }

    public OfferDTO createOffer(OfferCreateDTO dto) {
        Offer offer = dto.asOffer();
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

}
