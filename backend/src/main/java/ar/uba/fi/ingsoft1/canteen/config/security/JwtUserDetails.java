package ar.uba.fi.ingsoft1.canteen.config.security;

public record JwtUserDetails (
        String username,
        String role
) {}