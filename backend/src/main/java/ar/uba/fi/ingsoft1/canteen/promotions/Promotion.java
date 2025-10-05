package ar.uba.fi.ingsoft1.canteen.promotions;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class Promotion {
    @Id
    @GeneratedValue
    private Long id;

}
