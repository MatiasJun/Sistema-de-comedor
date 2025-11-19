package ar.uba.fi.ingsoft1.canteen.offers;

import ar.uba.fi.ingsoft1.canteen.offers.benefits.*;
import ar.uba.fi.ingsoft1.canteen.offers.conditions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OfferServiceTest {

    @Mock
    private OfferRepository offerRepository;

    @InjectMocks
    private OfferService offerService;

    private Offer offer;

    @BeforeEach
    void setUp() {
        offer = new Offer();
        offer.setId(1L);
        offer.setName("Test Offer");
        offer.setDescription("Test Description");
        offer.setAvailable(true);
        offer.setConditions(List.of(new MinAmountOfferCondition(100.0)));
        offer.setBenefits(List.of(new FixedAmountOfferBenefit(50.0f)));
    }

    @Test
    void getOffers_shouldReturnAllOffers() {
        when(offerRepository.findAll()).thenReturn(List.of(offer));

        List<Offer> result = offerService.getOffers();

        assertEquals(1, result.size());
        verify(offerRepository).findAll();
    }

    @Test
    void getAvailableOffers_shouldReturnOnlyAvailable() {
        when(offerRepository.findByAvailableTrue()).thenReturn(List.of(offer));

        List<Offer> result = offerService.getAvailableOffers();

        assertEquals(1, result.size());
        verify(offerRepository).findByAvailableTrue();
    }

    @Test
    void getOfferById_shouldReturnOffer() {
        when(offerRepository.findById(1L)).thenReturn(Optional.of(offer));

        Optional<OfferDTO> result = offerService.getOfferById(1L);

        assertTrue(result.isPresent());
        assertEquals("Test Offer", result.get().name());
    }

    @Test
    void getOfferById_shouldReturnEmpty() {
        when(offerRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<OfferDTO> result = offerService.getOfferById(999L);

        assertFalse(result.isPresent());
    }

    @Test
    void updateOffer_shouldUpdateWhenExists() {
        OfferUpdateDTO updateDTO = new OfferUpdateDTO(Optional.of("Updated Description"));

        when(offerRepository.findById(1L)).thenReturn(Optional.of(offer));
        when(offerRepository.save(any(Offer.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<OfferDTO> result = offerService.updateOffer(1L, updateDTO);

        assertTrue(result.isPresent());
        verify(offerRepository).save(any(Offer.class));
    }

    @Test
    void updateOffer_shouldReturnEmptyWhenNotExists() {
        OfferUpdateDTO updateDTO = new OfferUpdateDTO(Optional.of("Updated Description"));

        when(offerRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<OfferDTO> result = offerService.updateOffer(999L, updateDTO);

        assertFalse(result.isPresent());
    }

    @Test
    void setEnabled_shouldEnableOffer() {
        when(offerRepository.findById(1L)).thenReturn(Optional.of(offer));
        when(offerRepository.save(any(Offer.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<OfferDTO> result = offerService.setEnabled(1L, true);

        assertTrue(result.isPresent());
        verify(offerRepository).save(any(Offer.class));
    }

    @Test
    void setEnabled_shouldDisableOffer() {
        when(offerRepository.findById(1L)).thenReturn(Optional.of(offer));
        when(offerRepository.save(any(Offer.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<OfferDTO> result = offerService.setEnabled(1L, false);

        assertTrue(result.isPresent());
    }

    @Test
    void createOffer_shouldValidateEmptyConditions() {
        MinAmountOfferConditionDTO conditionDTO = new MinAmountOfferConditionDTO(100.0);
        FixedAmountOfferBenefitDTO benefitDTO = new FixedAmountOfferBenefitDTO(50.0f);

        OfferCreateDTO createDTO = new OfferCreateDTO(
                "Offer",
                "Description",
                Collections.emptyList(),
                List.of(benefitDTO));

        assertThrows(IllegalArgumentException.class, () -> offerService.createOffer(createDTO));
    }

    @Test
    void createOffer_shouldValidateEmptyBenefits() {
        MinAmountOfferConditionDTO conditionDTO = new MinAmountOfferConditionDTO(100.0);

        OfferCreateDTO createDTO = new OfferCreateDTO(
                "Offer",
                "Description",
                List.of(conditionDTO),
                Collections.emptyList());

        assertThrows(IllegalArgumentException.class, () -> offerService.createOffer(createDTO));
    }

    @Test
    void createOffer_shouldValidateNullPercentage() {
        MinAmountOfferConditionDTO conditionDTO = new MinAmountOfferConditionDTO(100.0);
        ProductCategoryPercentageDiscountOfferBenefitDTO benefitDTO = new ProductCategoryPercentageDiscountOfferBenefitDTO(
                "Category", null);

        OfferCreateDTO createDTO = new OfferCreateDTO(
                "Offer",
                "Description",
                List.of(conditionDTO),
                List.of(benefitDTO));

        assertThrows(IllegalArgumentException.class, () -> offerService.createOffer(createDTO));
    }

    @Test
    void createOffer_shouldValidateInvalidPercentage() {
        MinAmountOfferConditionDTO conditionDTO = new MinAmountOfferConditionDTO(100.0);
        ProductCategoryPercentageDiscountOfferBenefitDTO benefitDTO = new ProductCategoryPercentageDiscountOfferBenefitDTO(
                "Category", 150);

        OfferCreateDTO createDTO = new OfferCreateDTO(
                "Offer",
                "Description",
                List.of(conditionDTO),
                List.of(benefitDTO));

        assertThrows(IllegalArgumentException.class, () -> offerService.createOffer(createDTO));
    }

    @Test
    void createOffer_shouldValidateInvalidFixedAmount() {
        MinAmountOfferConditionDTO conditionDTO = new MinAmountOfferConditionDTO(100.0);
        FixedAmountOfferBenefitDTO benefitDTO = new FixedAmountOfferBenefitDTO(-50.0f);

        OfferCreateDTO createDTO = new OfferCreateDTO(
                "Offer",
                "Description",
                List.of(conditionDTO),
                List.of(benefitDTO));

        assertThrows(IllegalArgumentException.class, () -> offerService.createOffer(createDTO));
    }

    @Test
    void createOffer_shouldValidateInvalidFreeItemQuantity() {
        MinAmountOfferConditionDTO conditionDTO = new MinAmountOfferConditionDTO(100.0);
        FreeProductOfferBenefitDTO benefitDTO = new FreeProductOfferBenefitDTO(1L, 0);

        OfferCreateDTO createDTO = new OfferCreateDTO(
                "Offer",
                "Description",
                List.of(conditionDTO),
                List.of(benefitDTO));

        assertThrows(IllegalArgumentException.class, () -> offerService.createOffer(createDTO));
    }

    @Test
    void createOffer_shouldValidateInvalidMinAmount() {
        MinAmountOfferConditionDTO conditionDTO = new MinAmountOfferConditionDTO(-100.0);
        FixedAmountOfferBenefitDTO benefitDTO = new FixedAmountOfferBenefitDTO(50.0f);

        OfferCreateDTO createDTO = new OfferCreateDTO(
                "Offer",
                "Description",
                List.of(conditionDTO),
                List.of(benefitDTO));

        assertThrows(IllegalArgumentException.class, () -> offerService.createOffer(createDTO));
    }

    @Test
    void createOffer_shouldValidateInvalidHasItemQuantity() {
        HasProductOfferConditionDTO conditionDTO = new HasProductOfferConditionDTO(1L, 0);
        FixedAmountOfferBenefitDTO benefitDTO = new FixedAmountOfferBenefitDTO(50.0f);

        OfferCreateDTO createDTO = new OfferCreateDTO(
                "Offer",
                "Description",
                List.of(conditionDTO),
                List.of(benefitDTO));

        assertThrows(IllegalArgumentException.class, () -> offerService.createOffer(createDTO));
    }

    @Test
    void createOffer_shouldValidateEmptyWeekdays() {
        WeekdayOfferConditionDTO conditionDTO = new WeekdayOfferConditionDTO(Collections.emptyList());
        FixedAmountOfferBenefitDTO benefitDTO = new FixedAmountOfferBenefitDTO(50.0f);

        OfferCreateDTO createDTO = new OfferCreateDTO(
                "Offer",
                "Description",
                List.of(conditionDTO),
                List.of(benefitDTO));

        assertThrows(IllegalArgumentException.class, () -> offerService.createOffer(createDTO));
    }

    @Test
    void createOffer_shouldCreateSuccessfullyWithValidData() {
        MinAmountOfferConditionDTO conditionDTO = new MinAmountOfferConditionDTO(100.0);
        FixedAmountOfferBenefitDTO benefitDTO = new FixedAmountOfferBenefitDTO(50.0f);

        OfferCreateDTO createDTO = new OfferCreateDTO(
                "Valid Offer",
                "Valid Description",
                List.of(conditionDTO),
                List.of(benefitDTO));

        when(offerRepository.save(any(Offer.class))).thenAnswer(inv -> {
            Offer o = inv.getArgument(0);
            o.setId(2L);
            return o;
        });

        OfferDTO result = offerService.createOffer(createDTO);

        assertNotNull(result);
        assertEquals("Valid Offer", result.name());
        verify(offerRepository).save(any(Offer.class));
    }
}
