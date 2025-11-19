package ar.uba.fi.ingsoft1.canteen.offers;

import java.util.List;
import java.util.stream.Collectors;

import ar.uba.fi.ingsoft1.canteen.offers.benefits.OfferBenefit;
import ar.uba.fi.ingsoft1.canteen.offers.benefits.OfferBenefitDTO;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.OfferCondition;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.OfferConditionDTO;
import jakarta.validation.constraints.NotNull;

public record OfferCreateDTO(
                @NotNull String name,
                @NotNull String description,
                List<OfferConditionDTO> conditions,
                List<OfferBenefitDTO> benefits) {

        public Offer asOffer() {

                List<OfferCondition> offerConditions = conditions != null ? conditions.stream()
                                .map(OfferConditionDTO::asOfferCondition)
                                .collect(Collectors.toList()) : List.of();

                List<OfferBenefit> offerBenefits = benefits != null ? benefits.stream()
                                .map(OfferBenefitDTO::asOfferBenefit)
                                .collect(Collectors.toList()) : List.of();

                Offer offer = new Offer(name, description, offerConditions, offerBenefits, false);
                return offer;
        }
}
