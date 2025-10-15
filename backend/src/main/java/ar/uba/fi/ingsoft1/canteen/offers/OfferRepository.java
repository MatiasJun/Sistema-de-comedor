package ar.uba.fi.ingsoft1.canteen.offers;


import ar.uba.fi.ingsoft1.canteen.combos.Combo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OfferRepository extends JpaRepository<Offer, Long>  {
    List<Offer> findByAvailableTrue();
}
