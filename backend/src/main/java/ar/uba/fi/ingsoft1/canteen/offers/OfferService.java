package ar.uba.fi.ingsoft1.canteen.offers;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.uba.fi.ingsoft1.canteen.offers.conditions.OfferCondition;
import ar.uba.fi.ingsoft1.canteen.offers.benefits.OfferBenefit;
import ar.uba.fi.ingsoft1.canteen.offers.benefits.PercentageDiscountOfferBenefit;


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
        return offerRepository.findByAvailableTrue();
    }

    public Optional<OfferDTO> getOfferById(long id) {
        return offerRepository.findById(id).map(OfferDTO::new);
    }

    @Transactional
    public OfferDTO createOffer(OfferCreateDTO dto) {

        Offer offer = dto.asOffer();

        // Validar que tenga al menos 1 condición y 1 beneficio
        validateNonEmpty(offer.getConditions(), offer.getBenefits());

        // Validar porcentajes de descuento (nuevo)
        validatePercentageDiscounts(offer.getBenefits());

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

    private void validateNonEmpty(List<OfferCondition> conditions, List<OfferBenefit> benefits) {
        if (conditions == null || conditions.isEmpty()) {
            throw new IllegalArgumentException("La oferta debe tener al menos una condición");
        }

        if (benefits == null || benefits.isEmpty()) {
            throw new IllegalArgumentException("La oferta debe tener al menos un beneficio");
        }
    }

    private void validatePercentageDiscounts(List<OfferBenefit> benefits) {
        for (OfferBenefit benefit : benefits) {
            if (benefit instanceof PercentageDiscountOfferBenefit discount) {

                Integer pct = discount.getPercentage();

                if (pct == null) {
                    throw new IllegalArgumentException("El porcentaje de descuento no puede ser null.");
                }

                if (pct <= 0 || pct > 100) {
                    throw new IllegalArgumentException("El porcentaje de descuento debe ser mayor a 0 y menor o igual a 100.");
                }
            }
        }
    }

}
