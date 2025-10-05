package ar.uba.fi.ingsoft1.canteen.individual_products;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class IndividualProduct {

    @Id
    @GeneratedValue
    private Long id;
}
