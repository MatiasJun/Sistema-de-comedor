package ar.uba.fi.ingsoft1.product_example.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

import java.util.function.Function;

public record UserCreateDTO(
        @Email String username,
        @NotBlank String nombre,
        @NotBlank String apellido,
        @NotBlank String domicilio,
        @Min(18) @Max(100) Byte edad,
        @NotBlank String genero,
        @Size(min = 8, max = 20) String password,
        @NotBlank String role
) implements UserCredentials {
    public User asUser(Function<String, String> encryptPassword) {
        return new User(username,
                nombre,
                apellido,
                encryptPassword.apply(password),
                domicilio,
                edad,
                genero,
                role
        );
    }
}
