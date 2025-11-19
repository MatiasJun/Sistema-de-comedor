package ar.uba.fi.ingsoft1.canteen.products;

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
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductRestController.class)
class ProductRestControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockBean
        private ProductService productService;

        @MockBean
        private JwtService jwtService;

        @Test
        void getProducts_asAdmin_shouldReturnAllProducts() throws Exception {
                ProductDTO product = new ProductDTO(1L, "Pizza", "Delicious pizza", "Food", 500.0f, 100, true);

                when(productService.getAllProducts()).thenReturn(List.of(product));

                mockMvc.perform(get("/products")
                                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                                                .authorities(new SimpleGrantedAuthority("ADMIN"))))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].id").value(1))
                                .andExpect(jsonPath("$[0].name").value("Pizza"));
        }

        @Test
        void getProducts_asUser_shouldReturnAvailableProducts() throws Exception {
                ProductDTO product = new ProductDTO(1L, "Pizza", "Delicious pizza", "Food", 500.0f, 100, true);

                when(productService.getProducts()).thenReturn(List.of(product));

                mockMvc.perform(get("/products")
                                .with(SecurityMockMvcRequestPostProcessors.user("user")
                                                .authorities(new SimpleGrantedAuthority("USER"))))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].id").value(1));
        }

        @Test
        void getProductById_whenExists_shouldReturnProduct() throws Exception {
                ProductDTO product = new ProductDTO(1L, "Pizza", "Delicious pizza", "Food", 500.0f, 100, true);

                when(productService.getProductById(1L)).thenReturn(Optional.of(product));

                mockMvc.perform(get("/products/1")
                                .with(SecurityMockMvcRequestPostProcessors.user("user")))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.name").value("Pizza"));
        }

        @Test
        void getProductById_whenNotExists_shouldReturn404() throws Exception {
                when(productService.getProductById(999L)).thenReturn(Optional.empty());

                mockMvc.perform(get("/products/999")
                                .with(SecurityMockMvcRequestPostProcessors.user("user")))
                                .andExpect(status().isNotFound());
        }

        @Test
        void createProduct_shouldReturnCreatedProduct() throws Exception {
                ProductCreateDTO createDTO = new ProductCreateDTO("Pizza", "Delicious pizza", "Food",
                                500.0f, Set.of(new IngredientQuantityDTO(1L, 2)), null, true);
                ProductDTO createdProduct = new ProductDTO(1L, "Pizza", "Delicious pizza", "Food", 500.0f, 100, true);

                when(productService.createProduct(any(ProductCreateDTO.class))).thenReturn(createdProduct);

                mockMvc.perform(post("/products")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                                                .authorities(new SimpleGrantedAuthority("ADMIN")))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createDTO)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.name").value("Pizza"));
        }

        @Test
        void updateProduct_whenExists_shouldReturnUpdatedProduct() throws Exception {
                ProductUpdateDTO updateDTO = new ProductUpdateDTO(Optional.of(600.0f));
                ProductDTO updatedProduct = new ProductDTO(1L, "Pizza", "Delicious pizza", "Food", 600.0f, 100, true);

                when(productService.updateProduct(eq(1L), any(ProductUpdateDTO.class)))
                                .thenReturn(Optional.of(updatedProduct));

                mockMvc.perform(patch("/products/1")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                                                .authorities(new SimpleGrantedAuthority("ADMIN")))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateDTO)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.price").value(600.0));
        }

        @Test
        void updateProduct_whenNotExists_shouldReturnEmptyOptional() throws Exception {
                ProductUpdateDTO updateDTO = new ProductUpdateDTO(Optional.of(600.0f));

                when(productService.updateProduct(eq(999L), any(ProductUpdateDTO.class)))
                                .thenReturn(Optional.empty());

                mockMvc.perform(patch("/products/999")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                                                .authorities(new SimpleGrantedAuthority("ADMIN")))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateDTO)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").doesNotExist());
        }

        @Test
        void updateProductStatus_whenExists_shouldReturnUpdatedProduct() throws Exception {
                ProductDTO updatedProduct = new ProductDTO(1L, "Pizza", "Delicious pizza", "Food", 500.0f, 100, false);

                when(productService.setStatus(1L, Status.DESHABILITADO)).thenReturn(Optional.of(updatedProduct));

                mockMvc.perform(patch("/products/1/status")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                                                .authorities(new SimpleGrantedAuthority("ADMIN")))
                                .param("status", "DESHABILITADO"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.available").value(false));
        }

        @Test
        void updateProductStatus_whenNotExists_shouldReturn404() throws Exception {
                when(productService.setStatus(999L, Status.DESHABILITADO)).thenReturn(Optional.empty());

                mockMvc.perform(patch("/products/999/status")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .with(SecurityMockMvcRequestPostProcessors.user("admin")
                                                .authorities(new SimpleGrantedAuthority("ADMIN")))
                                .param("status", "DESHABILITADO"))
                                .andExpect(status().isNotFound());
        }
}