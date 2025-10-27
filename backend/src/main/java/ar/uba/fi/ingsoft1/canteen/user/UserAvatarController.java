package ar.uba.fi.ingsoft1.canteen.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/users")
public class UserAvatarController {

    private static final String UPLOAD_DIR = "uploads/avatars/";

    private final UserRepository userRepository;

    @Autowired
    public UserAvatarController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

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
}
