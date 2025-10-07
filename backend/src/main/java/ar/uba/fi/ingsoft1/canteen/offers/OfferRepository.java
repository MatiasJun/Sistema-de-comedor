package ar.uba.fi.ingsoft1.canteen.offers;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OfferRepository extends JpaRepository<Offer, Long>  {

    Optional<Offer> findByNameContainingAndAvailable(String name);
}
