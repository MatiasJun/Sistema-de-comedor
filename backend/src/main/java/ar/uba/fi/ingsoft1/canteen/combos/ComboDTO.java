package ar.uba.fi.ingsoft1.canteen.combos;

public record ComboDTO (
        long id,
        String name,
        String description,
        float price,
        boolean available
){
    public ComboDTO(Combo combo){
        this(combo.getId(), combo.getName(), combo.getDescription(), combo.getPrice(), combo.isAvailable());
    }


}

