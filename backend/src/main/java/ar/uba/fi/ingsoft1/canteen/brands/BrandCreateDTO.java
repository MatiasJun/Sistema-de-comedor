package ar.uba.fi.ingsoft1.canteen.brands;

import lombok.NonNull;

public record BrandCreateDTO(
        @NonNull String name
) {
    public Brand asBrand() {
        return new Brand(name);
    }
}
