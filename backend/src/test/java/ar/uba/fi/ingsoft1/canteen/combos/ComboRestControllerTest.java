package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.config.security.JwtService;
import ar.uba.fi.ingsoft1.canteen.products.Status;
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
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ComboRestController.class)
class ComboRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ComboService comboService;

    @MockBean
    private JwtService jwtService;

    @Test
    void getCombos_asAdmin_shouldReturnAllCombos() throws Exception {
        ComboDTO combo = new ComboDTO(1L, "Combo Pizza", "Pizza + Drink", 800.0f, 50, true);

        when(comboService.getAllCombos()).thenReturn(List.of(combo));

        mockMvc.perform(get("/combos")
                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                        .authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Combo Pizza"));
    }

    @Test
    void getCombos_asUser_shouldReturnAvailableCombos() throws Exception {
        ComboDTO combo = new ComboDTO(1L, "Combo Pizza", "Pizza + Drink", 800.0f, 50, true);

        when(comboService.getCombos()).thenReturn(List.of(combo));

        mockMvc.perform(get("/combos")
                .with(SecurityMockMvcRequestPostProcessors.user("user")
                        .authorities(new SimpleGrantedAuthority("USER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void getComboById_whenExists_shouldReturnCombo() throws Exception {
        ComboDTO combo = new ComboDTO(1L, "Combo Pizza", "Pizza + Drink", 800.0f, 50, true);

        when(comboService.getComboById(1L)).thenReturn(Optional.of(combo));

        mockMvc.perform(get("/combos/1")
                .with(SecurityMockMvcRequestPostProcessors.user("user")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Combo Pizza"));
    }

    @Test
    void getComboById_whenNotExists_shouldReturn404() throws Exception {
        when(comboService.getComboById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/combos/999")
                .with(SecurityMockMvcRequestPostProcessors.user("user")))
                .andExpect(status().isNotFound());
    }

    @Test
    void createCombo_shouldReturnCreatedCombo() throws Exception {
        ComboCreateDTO createDTO = new ComboCreateDTO("Combo Pizza", "Pizza + Drink",
                800.0f, true, Set.of(new ProductQuantityDTO(1L, 1)));
        ComboDTO createdCombo = new ComboDTO(1L, "Combo Pizza", "Pizza + Drink", 800.0f, 50, true);

        when(comboService.createCombo(any(ComboCreateDTO.class))).thenReturn(createdCombo);

        mockMvc.perform(post("/combos")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                        .authorities(new SimpleGrantedAuthority("ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Combo Pizza"));
    }

    @Test
    void updateCombo_whenExists_shouldReturnUpdatedCombo() throws Exception {
        ComboUpdateDTO updateDTO = new ComboUpdateDTO(Optional.of(900.0f));
        ComboDTO updatedCombo = new ComboDTO(1L, "Combo Pizza", "Pizza + Drink", 900.0f, 50, true);

        when(comboService.updateCombo(eq(1L), any(ComboUpdateDTO.class)))
                .thenReturn(Optional.of(updatedCombo));

        mockMvc.perform(patch("/combos/1")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                        .authorities(new SimpleGrantedAuthority("ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(900.0));
    }

    @Test
    void updateCombo_whenNotExists_shouldReturn404() throws Exception {
        ComboUpdateDTO updateDTO = new ComboUpdateDTO(Optional.of(900.0f));

        when(comboService.updateCombo(eq(999L), any(ComboUpdateDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(patch("/combos/999")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                        .authorities(new SimpleGrantedAuthority("ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateComboStatus_whenExists_shouldReturnUpdatedCombo() throws Exception {
        ComboDTO updatedCombo = new ComboDTO(1L, "Combo Pizza", "Pizza + Drink", 800.0f, 50, false);

        when(comboService.setStatus(1L, Status.DESHABILITADO)).thenReturn(Optional.of(updatedCombo));

        mockMvc.perform(patch("/combos/1/status")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                        .authorities(new SimpleGrantedAuthority("ADMIN")))
                .param("status", "DESHABILITADO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));
    }

    @Test
    void updateComboStatus_whenNotExists_shouldReturn404() throws Exception {
        when(comboService.setStatus(999L, Status.DESHABILITADO)).thenReturn(Optional.empty());

        mockMvc.perform(patch("/combos/999/status")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                        .authorities(new SimpleGrantedAuthority("ADMIN")))
                .param("status", "DESHABILITADO"))
                .andExpect(status().isNotFound());
    }

    @Test
    void toggleCombo_shouldEnableCombo() throws Exception {
        ComboDTO updatedCombo = new ComboDTO(1L, "Combo Pizza", "Pizza + Drink", 800.0f, 50, true);

        when(comboService.setEnabled(1L, true)).thenReturn(Optional.of(updatedCombo));

        mockMvc.perform(patch("/combos/1/enabled")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                        .authorities(new SimpleGrantedAuthority("ADMIN")))
                .param("enabled", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void toggleCombo_shouldDisableCombo() throws Exception {
        ComboDTO updatedCombo = new ComboDTO(1L, "Combo Pizza", "Pizza + Drink", 800.0f, 50, false);

        when(comboService.setEnabled(1L, false)).thenReturn(Optional.of(updatedCombo));

        mockMvc.perform(patch("/combos/1/enabled")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                        .authorities(new SimpleGrantedAuthority("ADMIN")))
                .param("enabled", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));
    }
}
