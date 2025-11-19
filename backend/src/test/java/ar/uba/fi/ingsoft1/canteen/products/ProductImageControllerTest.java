package ar.uba.fi.ingsoft1.canteen.products;

import ar.uba.fi.ingsoft1.canteen.config.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashSet;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductImageController.class)
class ProductImageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductRepository productRepository;

    @MockBean
    private JwtService jwtService;

    private Product createSampleProduct() {
        return new Product("Pizza", "Delicious", "Food", 100.0f, new HashSet<>(), true);
    }

    @Test
    @WithMockUser
    void uploadImage_whenProductExists_shouldSaveImage() throws Exception {
        Product product = createSampleProduct();
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                "test image content".getBytes());

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        mockMvc.perform(multipart("/products/1/image")
                .file(file)
                .with(request -> {
                    request.setMethod("PUT");
                    return request;
                })
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("Avatar guardado en la base de datos correctamente."));

        verify(productRepository).save(any(Product.class));
    }

    @Test
    @WithMockUser
    void uploadImage_whenProductNotFound_shouldReturnNotFound() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                "test image content".getBytes());

        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(multipart("/products/999/image")
                .file(file)
                .with(request -> {
                    request.setMethod("PUT");
                    return request;
                })
                .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void uploadImage_whenFileIsNotImage_shouldReturnBadRequest() throws Exception {
        Product product = createSampleProduct();
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "test content".getBytes());

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        mockMvc.perform(multipart("/products/1/image")
                .file(file)
                .with(request -> {
                    request.setMethod("PUT");
                    return request;
                })
                .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Solo se permiten imágenes."));

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @WithMockUser
    void uploadImage_whenFileTooLarge_shouldReturnBadRequest() throws Exception {
        Product product = createSampleProduct();
        byte[] largeContent = new byte[3 * 1024 * 1024]; // 3MB
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                largeContent);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        mockMvc.perform(multipart("/products/1/image")
                .file(file)
                .with(request -> {
                    request.setMethod("PUT");
                    return request;
                })
                .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("El archivo no puede superar los 2MB."));

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @WithMockUser
    void uploadImage_whenSaveThrowsException_shouldReturnInternalServerError() throws Exception {
        Product product = createSampleProduct();

        // Create a mock file that will cause an IOException when reading bytes
        MockMultipartFile file = mock(MockMultipartFile.class);
        when(file.getContentType()).thenReturn("image/jpeg");
        when(file.getSize()).thenReturn(1024L);
        when(file.getBytes()).thenThrow(new java.io.IOException("Error reading file"));
        when(file.getName()).thenReturn("file");
        when(file.getOriginalFilename()).thenReturn("test.jpg");

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        mockMvc.perform(multipart("/products/1/image")
                .file(file)
                .with(request -> {
                    request.setMethod("PUT");
                    return request;
                })
                .with(csrf()))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Error al procesar el archivo")));
    }

    @Test
    @WithMockUser
    void getImage_whenProductHasImage_shouldReturnImage() throws Exception {
        Product product = createSampleProduct();
        byte[] imageData = "image data".getBytes();
        product.setImage(imageData);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        mockMvc.perform(get("/products/1/image"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/webp"))
                .andExpect(content().bytes(imageData));
    }

    @Test
    @WithMockUser
    void getImage_whenProductNotFound_shouldReturnNotFound() throws Exception {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/products/999/image"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void getImage_whenProductHasNoImage_shouldReturnDefaultImage() throws Exception {
        Product product = createSampleProduct();
        product.setImage(null);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        mockMvc.perform(get("/products/1/image"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/webp"));
    }

    @Test
    @WithMockUser
    void getImage_whenProductHasEmptyImage_shouldReturnDefaultImage() throws Exception {
        Product product = createSampleProduct();
        product.setImage(new byte[0]);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        mockMvc.perform(get("/products/1/image"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/webp"));
    }

    @Test
    @WithMockUser
    void deleteImage_whenProductExists_shouldDeleteImage() throws Exception {
        Product product = createSampleProduct();
        product.setImage("old image".getBytes());

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        mockMvc.perform(delete("/products/1/image")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("Imagen restaurada a predeterminada."));

        verify(productRepository).save(any(Product.class));
    }

    @Test
    @WithMockUser
    void deleteImage_whenProductNotFound_shouldReturnNotFound() throws Exception {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/products/999/image")
                .with(csrf()))
                .andExpect(status().isNotFound());

        verify(productRepository, never()).save(any(Product.class));
    }
}
