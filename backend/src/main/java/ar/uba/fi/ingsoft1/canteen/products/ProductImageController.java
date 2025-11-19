package ar.uba.fi.ingsoft1.canteen.products;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/products")
public class ProductImageController {

    private final ProductRepository productRepository;

    @Autowired
    public ProductImageController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @PutMapping("/{id}/image")
    public ResponseEntity<String> uploadImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        try {
            Product product = productRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

            if (!file.getContentType().startsWith("image/")) {
                return ResponseEntity.badRequest().body("Solo se permiten imágenes.");
            }

            if (file.getSize() > 2 * 1024 * 1024) { // 2MB
                return ResponseEntity.badRequest().body("El archivo no puede superar los 2MB.");
            }

            product.setImage(file.getBytes());
            productRepository.save(product);

            return ResponseEntity.ok("Avatar guardado en la base de datos correctamente.");

        } catch (IOException e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al procesar el archivo: " + e.getMessage());

        }
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable Long id) throws IOException {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

        byte[] image = product.getImage();

        if (image == null || image.length == 0) {
            return ResponseEntity.ok()
                    .header("Content-Type", "image/webp")
                    .body(Files.readAllBytes(Paths.get("images/generic_food.webp")));
        }

        return ResponseEntity.ok()
                .header("Content-Type", "image/webp")
                .body(image);
    }

    @DeleteMapping("/{id}/image")
    public ResponseEntity<String> deleteImage(@PathVariable Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

        product.setImage(null);

        productRepository.save(product);
        return ResponseEntity.ok("Imagen restaurada a predeterminada.");
    }

}
