package ar.uba.fi.ingsoft1.canteen.offers;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.uba.fi.ingsoft1.canteen.offers.conditions.OfferCondition;
import ar.uba.fi.ingsoft1.canteen.offers.benefits.OfferBenefit;
import ar.uba.fi.ingsoft1.canteen.offers.benefits.PercentageDiscountOfferBenefit;
import ar.uba.fi.ingsoft1.canteen.offers.benefits.FixedAmountOfferBenefit;
import ar.uba.fi.ingsoft1.canteen.offers.benefits.FreeItemOfferBenefit;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.HasItemOfferCondition;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.MinAmountOfferCondition;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.WeekdayOfferCondition;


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

        validateNonEmpty(offer.getConditions(), offer.getBenefits());
        validateBenefits(offer.getBenefits());
        validateConditions(offer.getConditions());

        return new OfferDTO(offerRepository.save(offer));
    }


    public Optional<OfferDTO> updateOffer(Long id, OfferUpdateDTO update) {
        return offerRepository.findById(id)
                .map(update::applyTo)
                .map(offerRepository::save)
                .map(OfferDTO::new);
    }

    public void deleteOffer(Long id){
        try {
            offerRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede borrar la oferta porque está siendo usada en órdenes");
        }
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

    private void validateBenefits(List<OfferBenefit> benefits) {
        for (OfferBenefit benefit : benefits) {

            if (benefit instanceof PercentageDiscountOfferBenefit pctBenefit) {
                Integer pct = pctBenefit.getPercentage();
                if (pct == null) {
                    throw new IllegalArgumentException("El porcentaje de descuento no puede ser null.");
                }
                if (pct <= 0 || pct > 100) {
                    throw new IllegalArgumentException("El porcentaje de descuento debe ser mayor a 0 y menor o igual a 100.");
                }
            }

            if (benefit instanceof FixedAmountOfferBenefit fixed) {
                Float amount = fixed.getAmount();
                if (amount == null) {
                    throw new IllegalArgumentException("El descuento fijo no puede ser null.");
                }
                if (amount <= 0) {
                    throw new IllegalArgumentException("El descuento fijo debe ser mayor a 0.");
                }
            }

            if (benefit instanceof FreeItemOfferBenefit freeItem) {
                Integer qty = freeItem.getQuantity();
                if (qty == null) {
                    throw new IllegalArgumentException("La cantidad de items gratis no puede ser null.");
                }
                if (qty <= 0) {
                    throw new IllegalArgumentException("La cantidad de items gratis debe ser mayor a 0.");
                }
            }

        }
    }

    private void validateConditions(List<OfferCondition> conditions) {
        for (OfferCondition condition : conditions) {

            if (condition instanceof HasItemOfferCondition hasItem) {
                Integer minQty = hasItem.getMinQuantity();
                if (minQty == null) {
                    throw new IllegalArgumentException("La condición de cantidad mínima no puede ser null.");
                }
                if (minQty <= 0) {
                    throw new IllegalArgumentException("La condición de cantidad mínima debe ser mayor a 0.");
                }
            }

            if (condition instanceof MinAmountOfferCondition minAmountCond) {
                Double minAmount = minAmountCond.getMinAmount();
                if (minAmount == null) {
                    throw new IllegalArgumentException("La condición de monto mínimo no puede ser null.");
                }
                if (minAmount <= 0) {
                    throw new IllegalArgumentException("La condición de monto mínimo debe ser mayor a 0.");
                }
            }

            if (condition instanceof WeekdayOfferCondition weekdayCond) {
                var weekdays = weekdayCond.getWeekdays();
                if (weekdays == null) {
                    throw new IllegalArgumentException("La condición de días de la semana no puede ser null.");
                }
                if (weekdays.isEmpty()) {
                    throw new IllegalArgumentException("La condición de días de la semana debe tener al menos un día.");
                }
            }
        }
    }



}
