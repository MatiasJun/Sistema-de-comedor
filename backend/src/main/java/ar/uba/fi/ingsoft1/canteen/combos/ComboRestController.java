package ar.uba.fi.ingsoft1.canteen.combos;

import ar.uba.fi.ingsoft1.canteen.products.Status;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/combos")
@Validated
@RequiredArgsConstructor
@Tag(name = "Combos")
public class ComboRestController {

    private final ComboService comboService;

    @GetMapping
    @Operation(summary = "Obtain all enabled combos")
    public ResponseEntity<List<ComboDTO>> getCombos(Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ADMIN"));

        if (isAdmin) {
            return ResponseEntity.ok(comboService.getAllCombos());
        }

        return ResponseEntity.ok(comboService.getCombos());
    }


    @GetMapping("/{id}")
    @Operation(summary = "Obtain combo by ID")
    public ResponseEntity<ComboDTO> getComboById(@PathVariable long id) {
        return comboService.getComboById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Create new combo")
    public ResponseEntity<ComboDTO> createCombo(@Valid @RequestBody ComboCreateDTO data) {
        ComboDTO created = comboService.createCombo(data);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Update combo")
    public ResponseEntity<ComboDTO> updateCombo(
            @PathVariable Long id,
            @Valid @RequestBody ComboUpdateDTO data
    ) {
        return comboService.updateCombo(id, data)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 🔄 Endpoint nuevo para cambiar estado con enum
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Update combo status (HABILITADO/DESHABILITADO)")
    public ResponseEntity<ComboDTO> updateComboStatus(
            @PathVariable Long id,
            @RequestParam Status status
    ) {
        return comboService.setStatus(id, status)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Mantengo este por compatibilidad
    @PatchMapping("/{id}/enabled")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Enable or disable combo")
    public ResponseEntity<ComboDTO> toggleCombo(@PathVariable Long id, @RequestParam boolean enabled) {
        return comboService.setEnabled(id, enabled)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
