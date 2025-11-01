package ar.uba.fi.ingsoft1.canteen.products;

import java.util.Optional;

record ProductUpdateDTO(
        Optional<Float> price
        //Optional<Integer> stock
) {
    public Product applyTo(Product product) {
        price.ifPresent(product::setPrice);
        //stock.ifPresent(product::setStock);
        return product;
    }
}
