package ar.uba.fi.ingsoft1.canteen.ingredients;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.web.bind.annotation.RestController;


@RequestMapping("/ingredients")
@Validated
@RequiredArgsConstructor
@Tag(name = "ingredients")
@RestController
public class IngredientRestController {

    private final IngredientService ingredientService;

    @GetMapping
    @Operation(summary = "Obtain all ingredients")
    public ResponseEntity<List<IngredientDTO>> getIngredients() {
        return ResponseEntity.ok(ingredientService.getIngredients());
    }


    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Create new Ingredient")
    public ResponseEntity<IngredientDTO> createIngredient(@Valid @RequestBody IngredientCreateDTO data) {
        IngredientDTO created = ingredientService.createIngredient(data);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping("/{id}")
    @Operation(summary = "Update Ingredient")
    public ResponseEntity<IngredientDTO> updateIngredient(
            @PathVariable Long id,
            @Valid @RequestBody IngredientUpdateDTO data
    ) {
        return ingredientService.updateIngredient(id, data)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


}
