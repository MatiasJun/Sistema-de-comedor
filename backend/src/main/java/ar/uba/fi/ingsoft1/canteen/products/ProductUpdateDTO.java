package ar.uba.fi.ingsoft1.canteen.products;

import java.util.Optional;

record ProductUpdateDTO(
        Optional<Float> price
) {
    public Product applyTo(Product product) {
        price.ifPresent(product::setPrice);
        return product;
    }
}
