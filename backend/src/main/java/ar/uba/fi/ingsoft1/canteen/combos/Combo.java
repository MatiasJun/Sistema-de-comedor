package ar.uba.fi.ingsoft1.canteen.combos;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class Combo {
    @Id
    @GeneratedValue
    private Long id;

}
