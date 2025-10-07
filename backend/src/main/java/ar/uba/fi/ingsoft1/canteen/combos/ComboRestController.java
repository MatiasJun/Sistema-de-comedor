package ar.uba.fi.ingsoft1.canteen.combos;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/combos")
@Validated
@RequiredArgsConstructor
@Tag(name = "Combos")
public class ComboRestController {
    private final ComboService comboService;

    @GetMapping
    @Operation(summary = "Obtain all combos")
    public ResponseEntity<List<ComboDTO>> getCombos(ComboSearchDTO filter) {
        return ResponseEntity.ok(comboService.getCombos(filter));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtain combo by ID")
    public ResponseEntity<ComboDTO> getComboById(@PathVariable long id) {
        return comboService.getComboById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Create new combo")
    public ResponseEntity<ComboDTO> createCombo(@Valid @RequestBody ComboCreateDTO data) {
        ComboDTO created = comboService.createCombo(data);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PatchMapping("/{id}")
    @Operation(summary = "Update combo")
    public ResponseEntity<ComboDTO> updateCombo(
            @PathVariable Long id,
            @Valid @RequestBody ComboUpdateDTO data
    ) {
        return comboService.updateCombo(id, data)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PatchMapping("/{id}/enabled")
    @Operation(summary = "Enable/disable combo")
    public ResponseEntity<ComboDTO> toggleCombo(@PathVariable Long id, @RequestParam boolean enabled) {
        return comboService.setEnabled(id, enabled)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
