package ar.uba.fi.ingsoft1.canteen.combos;

import java.util.Optional;

record ComboUpdateDTO (
    Optional<Float> price
) {
    public Combo applyTo(Combo combo) {
        price.ifPresent(combo::setPrice);
        return combo;
    }
}
