package ar.uba.fi.ingsoft1.canteen.promotions;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PromotionRepository extends JpaRepository<Promotion, Long>  {

    List<Promotion> findByAvailableTrue(); // ver que onda, podriamos obtener las promociones por las activas o no
    Optional<Promotion> findByName(String name);
}
