package ar.uba.fi.ingsoft1.canteen.products;

import ar.uba.fi.ingsoft1.canteen.offers.OfferDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@RequestMapping("/products")
@Validated
@RequiredArgsConstructor
@Tag(name = "Products")
class ProductRestController {
    private final ProductService productService;

    @GetMapping
    @Operation(summary = "get all products available")
    public List<ProductDTO> getProducts() {
        return productService.getProducts();
    }

    @GetMapping("/{id}")
    @Operation(summary = "get a product by id")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable long id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Create new product")
    public ProductDTO createProduct(
            @NonNull @RequestBody ProductCreateDTO data
    ) {
        return productService.createProduct(data);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Update product")
    public Optional<ProductDTO> updateProduct(
            @PathVariable Long id,
            @NonNull @RequestBody ProductUpdateDTO data
    ) {
        return productService.updateProduct(id, data);
    }


    // para probar por ahora, mas tarde queda interno
    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping("/{id}/available")
    @Operation(summary = "check if the product has sufficient stock")
    public ResponseEntity<ProductDTO> getProductAvailable(@PathVariable Long id) {
        return productService.checkProductAvailable(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping("/{id}/enabled")
    @Operation(summary = "Turns enable-disable product")
    public ResponseEntity<ProductDTO> toggleProduct(@PathVariable Long id, @RequestParam boolean enabled) {
        return productService.setAvailable(id, enabled)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }



}
