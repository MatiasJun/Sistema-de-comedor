package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.products.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@RestController
@RequestMapping("/combos")
public class ComboImageController {

    private final ComboRepository comboRepository;

    @Autowired
    public ComboImageController(ComboRepository comboRepository) {
        this.comboRepository = comboRepository;
    }

    @PutMapping("/{id}/image")
    public ResponseEntity<String> uploadImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            Combo combo = comboRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Combo no encontrado"));

            if (!file.getContentType().startsWith("image/")) {
                return ResponseEntity.badRequest().body("Solo se permiten imágenes.");
            }

            if (file.getSize() > 2 * 1024 * 1024) { // 2MB
                return ResponseEntity.badRequest().body("El archivo no puede superar los 2MB.");
            }

            combo.setImage(file.getBytes());
            comboRepository.save(combo);

            return ResponseEntity.ok("Avatar guardado en la base de datos correctamente.");

        } catch (IOException e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al procesar el archivo: " + e.getMessage());

        }
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable Long id) throws IOException {
        Combo combo = comboRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Combo no encontrado"));

        byte[] image = combo.getImage();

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
        Combo combo = comboRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Combo no encontrado"));

        combo.setImage(null);

        comboRepository.save(combo);
        return ResponseEntity.ok("Imagen restaurada a predeterminada.");
    }

}
