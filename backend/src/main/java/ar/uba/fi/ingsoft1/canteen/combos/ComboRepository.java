package ar.uba.fi.ingsoft1.canteen.combos;


import ar.uba.fi.ingsoft1.canteen.products.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComboRepository extends JpaRepository<Combo, Long>  {
    List<Combo> findByNameContainingAvailable(String namePart);
}
