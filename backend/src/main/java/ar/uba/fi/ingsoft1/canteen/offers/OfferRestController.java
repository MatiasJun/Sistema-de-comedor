package ar.uba.fi.ingsoft1.canteen.offers;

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


@RequestMapping("/offers")
@Validated
@RequiredArgsConstructor
@Tag(name = "offers")
@RestController
public class OfferRestController {


    private final OfferService offersService;

    @GetMapping
    @Operation(summary = "Obtain all available offers, or offers with some filter name")
    public ResponseEntity<List<OfferDTO>> getCombos(OfferSearchDTO filter) {
        return ResponseEntity.ok(offersService.getOffers(filter, true));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtain offer by ID")
    public ResponseEntity<OfferDTO> getOfferById(@PathVariable long id) {
        return offersService.getOfferById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Create new offer")
    public ResponseEntity<OfferDTO> createOffer(@Valid @RequestBody OfferCreateDTO data) {
        OfferDTO created = offersService.createOffer(data);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PatchMapping("/{id}")
    @Operation(summary = "Update offer")
    public ResponseEntity<OfferDTO> updateOffer(
            @PathVariable Long id,
            @Valid @RequestBody OfferUpdateDTO data
    ) {
        return offersService.updateOffer(id, data)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PatchMapping("/{id}/enabled")
    @Operation(summary = "Turns enable-disable combo")
    public ResponseEntity<OfferDTO> toggleCombo(@PathVariable Long id, @RequestParam boolean enabled) {
        return offersService.setEnabled(id, enabled)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
