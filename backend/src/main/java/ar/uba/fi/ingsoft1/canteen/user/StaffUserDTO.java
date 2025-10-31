package ar.uba.fi.ingsoft1.canteen.user;

public record StaffUserDTO(
        Long id,
        String name,
        String surname,
        String email,
        boolean hasAccess
){}
