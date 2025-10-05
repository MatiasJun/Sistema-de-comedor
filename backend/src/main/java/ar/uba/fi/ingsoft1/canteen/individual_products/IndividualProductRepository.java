package ar.uba.fi.ingsoft1.canteen.individual_products;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IndividualProductRepository extends JpaRepository<IndividualProduct, Long> {
    List<IndividualProduct> findByAvailableTrue();
}
