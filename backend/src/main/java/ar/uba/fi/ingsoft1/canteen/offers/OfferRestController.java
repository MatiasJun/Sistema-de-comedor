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
    @Operation(summary = "Obtain offers")
    public ResponseEntity<List<OfferDTO>> getOffers(
            @RequestParam(name = "only_available", required = false) Boolean onlyAvailable) {
        if (Boolean.TRUE.equals(onlyAvailable)) {
            return ResponseEntity.ok(offersService.getAvailableOffers().stream().map(OfferDTO::new).toList());
        }
        return ResponseEntity.ok(offersService.getOffers().stream().map(OfferDTO::new).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtain offer by ID")
    public ResponseEntity<OfferDTO> getOfferById(@PathVariable long id) {
        return offersService.getOfferById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Create new offer")
    public ResponseEntity<OfferDTO> createOffer(@Valid @RequestBody OfferCreateDTO data) {
        OfferDTO created = offersService.createOffer(data);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping("/{id}")
    @Operation(summary = "Update offer")
    public ResponseEntity<OfferDTO> updateOffer(
            @PathVariable Long id,
            @Valid @RequestBody OfferUpdateDTO data) {
        return offersService.updateOffer(id, data)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete offer")
    public ResponseEntity<Void> deleteOffer (@PathVariable Long id ) {
        offersService.deleteOffer(id);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping("/{id}/enabled")
    @Operation(summary = "Turns enable-disable offer")
    public ResponseEntity<OfferDTO> toggleOffer(@PathVariable Long id, @RequestParam boolean enabled) {
        return offersService.setEnabled(id, enabled)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
