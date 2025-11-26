package ar.uba.fi.ingsoft1.canteen.offers;

import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import ar.uba.fi.ingsoft1.canteen.offers.benefits.OfferBenefit;
import ar.uba.fi.ingsoft1.canteen.offers.benefits.OfferBenefitDTO;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.OfferCondition;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.OfferConditionDTO;

public record OfferDTO(
                long id,
                String name,
                String description,
                boolean available,
                List<OfferConditionDTO> conditions,
                List<OfferBenefitDTO> benefits) {

        private static final ObjectMapper objectMapper = new ObjectMapper()
                        .registerModule(new JavaTimeModule());

        public OfferDTO(Offer offer) {
                this(
                                offer.getId(),
                                offer.getName(),
                                offer.getDescription(),
                                offer.isAvailable(),
                                serializeConditions(offer.getConditions()),
                                serializeBenefits(offer.getBenefits()));
        }

        private static List<OfferConditionDTO> serializeConditions(List<OfferCondition> conditions) {
                return conditions.stream()
                                .map(condition -> objectMapper.convertValue(condition, OfferConditionDTO.class))
                                .collect(Collectors.toList());
        }

        private static List<OfferBenefitDTO> serializeBenefits(List<OfferBenefit> benefits) {
                return benefits.stream()
                                .map(benefit -> objectMapper.convertValue(benefit, OfferBenefitDTO.class))
                                .collect(Collectors.toList());
        }
}
