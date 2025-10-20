package ar.uba.fi.ingsoft1.canteen.ingredients;

import ar.uba.fi.ingsoft1.canteen.security.TestSecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = IngredientRestController.class)
@Import(TestSecurityConfig.class)
class IngredientRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IngredientService ingredientService;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ar.uba.fi.ingsoft1.canteen.config.security.JwtService jwtService;

    @Test
    void testGetIngredientsReturnsList() throws Exception {
        List<IngredientDTO> ingredients = List.of(
                new IngredientDTO(1L, "Tomate", 50),
                new IngredientDTO(2L, "Lechuga", 30)
        );

        when(ingredientService.getIngredients()).thenReturn(ingredients);

        mockMvc.perform(get("/ingredients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Tomate"))
                .andExpect(jsonPath("$[1].stock").value(30));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void testCreateIngredientReturns201() throws Exception {
        IngredientCreateDTO dto = new IngredientCreateDTO("Queso", 10);
        IngredientDTO created = new IngredientDTO(1L, "Queso", 10);

        when(ingredientService.createIngredient(any(IngredientCreateDTO.class))).thenReturn(created);

        mockMvc.perform(post("/ingredients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Queso"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void testUpdateIngredientWhenFoundReturns200() throws Exception {
        IngredientUpdateDTO updateDTO = new IngredientUpdateDTO(Optional.of(20));
        IngredientDTO updated = new IngredientDTO(1L, "Pan", 20);

        when(ingredientService.updateIngredient(eq(1L), any(IngredientUpdateDTO.class)))
                .thenReturn(Optional.of(updated));

        mockMvc.perform(patch("/ingredients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(20));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void testUpdateIngredientWhenNotFoundReturns404() throws Exception {
        IngredientUpdateDTO updateDTO = new IngredientUpdateDTO(Optional.of(10));

        when(ingredientService.updateIngredient(eq(99L), any(IngredientUpdateDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(patch("/ingredients/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound());
    }


}

