package ar.uba.fi.ingsoft1.canteen.user;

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
@RequestMapping("/users")
public class UserAvatarController {

    private final UserRepository userRepository;

    @Autowired
    public UserAvatarController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
/*
    @PostMapping("/{id}/avatar")
    public ResponseEntity<String> uploadAvatar(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // Crear carpeta si no existe
            Files.createDirectories(Paths.get(UPLOAD_DIR));

            // Nombre limpio del archivo
            String fileName = StringUtils.cleanPath(file.getOriginalFilename());
            Path filePath = Paths.get(UPLOAD_DIR + id + "_" + fileName);

            // Guardar archivo
            Files.write(filePath, file.getBytes());

            // Actualizar avatar del usuario
            user.setAvatarUrl(filePath.toString());
            userRepository.save(user);

            return ResponseEntity.ok("Avatar subido correctamente.");

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al subir el archivo: " + e.getMessage());
        }
    }
*/
    @PutMapping("/{id}/avatar")
    public ResponseEntity<String> uploadAvatar(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

            if (!file.getContentType().startsWith("image/")) {
                return ResponseEntity.badRequest().body("Solo se permiten imágenes.");
            }

            if (file.getSize() > 2 * 1024 * 1024) { // 2MB
                return ResponseEntity.badRequest().body("El archivo no puede superar los 2MB.");
            }

            user.setAvatar(file.getBytes());
            userRepository.save(user);

            return ResponseEntity.ok("Avatar guardado en la base de datos correctamente.");

        } catch (IOException e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al procesar el archivo: " + e.getMessage());

        }
    }

    @GetMapping("/{id}/avatar")
    public ResponseEntity<byte[]> getAvatar(@PathVariable Long id) throws IOException {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        byte[] avatar = user.getAvatar();

        if (avatar == null || avatar.length == 0) {
            return ResponseEntity.ok()
                    .header("Content-Type", "image/png")
                    .body(Files.readAllBytes(Paths.get("images/avatar.png")));
        }

        return ResponseEntity.ok()
                .header("Content-Type", "image/png")
                .body(avatar);
    }

    @DeleteMapping("/{id}/avatar")
    public ResponseEntity<String> deleteAvatar(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        user.setAvatar(null);

        userRepository.save(user);
        return ResponseEntity.ok("Avatar restaurado al predeterminado.");
    }

}
