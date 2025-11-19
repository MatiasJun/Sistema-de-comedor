package ar.uba.fi.ingsoft1.canteen.offers;

import ar.uba.fi.ingsoft1.canteen.config.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OfferRestController.class)
class OfferRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OfferService offerService;

    @MockBean
    private JwtService jwtService;

    @Test
    void getOffers_withoutFilter_shouldReturnAllOffers() throws Exception {
        Offer offer = new Offer("Weekend Special", "20% off on weekends", List.of(), List.of(), true);
        offer.setId(1L);

        when(offerService.getOffers()).thenReturn(List.of(offer));

        mockMvc.perform(get("/offers")
                .with(SecurityMockMvcRequestPostProcessors.user("user")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Weekend Special"));
    }

    @Test
    void getOffers_withOnlyAvailableTrue_shouldReturnAvailableOffers() throws Exception {
        Offer offer = new Offer("Weekend Special", "20% off on weekends", List.of(), List.of(), true);
        offer.setId(1L);

        when(offerService.getAvailableOffers()).thenReturn(List.of(offer));

        mockMvc.perform(get("/offers")
                .param("only_available", "true")
                .with(SecurityMockMvcRequestPostProcessors.user("user")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].available").value(true));
    }

    @Test
    void getOffers_withOnlyAvailableFalse_shouldReturnAllOffers() throws Exception {
        Offer offer = new Offer("Weekend Special", "20% off on weekends", List.of(), List.of(), false);
        offer.setId(1L);

        when(offerService.getOffers()).thenReturn(List.of(offer));

        mockMvc.perform(get("/offers")
                .param("only_available", "false")
                .with(SecurityMockMvcRequestPostProcessors.user("user")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void getOfferById_whenExists_shouldReturnOffer() throws Exception {
        OfferDTO offer = new OfferDTO(1L, "Weekend Special", "20% off on weekends", true, List.of(), List.of());

        when(offerService.getOfferById(1L)).thenReturn(Optional.of(offer));

        mockMvc.perform(get("/offers/1")
                .with(SecurityMockMvcRequestPostProcessors.user("user")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Weekend Special"));
    }

    @Test
    void getOfferById_whenNotExists_shouldReturn404() throws Exception {
        when(offerService.getOfferById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/offers/999")
                .with(SecurityMockMvcRequestPostProcessors.user("user")))
                .andExpect(status().isNotFound());
    }

    @Test
    void createOffer_shouldReturnCreatedOffer() throws Exception {
        OfferCreateDTO createDTO = new OfferCreateDTO("Weekend Special", "20% off on weekends",
                List.of(), List.of());
        OfferDTO createdOffer = new OfferDTO(1L, "Weekend Special", "20% off on weekends",
                false, List.of(), List.of());

        when(offerService.createOffer(any(OfferCreateDTO.class))).thenReturn(createdOffer);

        mockMvc.perform(post("/offers")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                        .authorities(new SimpleGrantedAuthority("ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Weekend Special"));
    }

    @Test
    void updateOffer_whenExists_shouldReturnUpdatedOffer() throws Exception {
        OfferUpdateDTO updateDTO = new OfferUpdateDTO(Optional.of("Updated description"));
        OfferDTO updatedOffer = new OfferDTO(1L, "Weekend Special", "Updated description",
                true, List.of(), List.of());

        when(offerService.updateOffer(eq(1L), any(OfferUpdateDTO.class)))
                .thenReturn(Optional.of(updatedOffer));

        mockMvc.perform(patch("/offers/1")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                        .authorities(new SimpleGrantedAuthority("ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Updated description"));
    }

    @Test
    void updateOffer_whenNotExists_shouldReturn404() throws Exception {
        OfferUpdateDTO updateDTO = new OfferUpdateDTO(Optional.of("Updated description"));

        when(offerService.updateOffer(eq(999L), any(OfferUpdateDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(patch("/offers/999")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                        .authorities(new SimpleGrantedAuthority("ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void toggleOffer_shouldEnableOffer() throws Exception {
        OfferDTO updatedOffer = new OfferDTO(1L, "Weekend Special", "20% off on weekends",
                true, List.of(), List.of());

        when(offerService.setEnabled(1L, true)).thenReturn(Optional.of(updatedOffer));

        mockMvc.perform(patch("/offers/1/enabled")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                        .authorities(new SimpleGrantedAuthority("ADMIN")))
                .param("enabled", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void toggleOffer_shouldDisableOffer() throws Exception {
        OfferDTO updatedOffer = new OfferDTO(1L, "Weekend Special", "20% off on weekends",
                false, List.of(), List.of());

        when(offerService.setEnabled(1L, false)).thenReturn(Optional.of(updatedOffer));

        mockMvc.perform(patch("/offers/1/enabled")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                        .authorities(new SimpleGrantedAuthority("ADMIN")))
                .param("enabled", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));
    }

    @Test
    void toggleOffer_whenNotExists_shouldReturn404() throws Exception {
        when(offerService.setEnabled(999L, true)).thenReturn(Optional.empty());

        mockMvc.perform(patch("/offers/999/enabled")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                        .authorities(new SimpleGrantedAuthority("ADMIN")))
                .param("enabled", "true"))
                .andExpect(status().isNotFound());
    }
}
