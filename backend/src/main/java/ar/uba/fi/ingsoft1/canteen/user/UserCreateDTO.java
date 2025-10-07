package ar.uba.fi.ingsoft1.canteen.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

import java.util.function.Function;

public record UserCreateDTO(
        @Email String mail,
        @NotBlank String name,
        @NotBlank String surname,
        @NotBlank String address,
        @Min(18) @Max(100) int age,
        @NotBlank Gender gender,
        @Size(min = 8, max = 20) String password,
        @NotBlank Role role
) implements UserCredentials {
    public User asUser(Function<String, String> encryptPassword) {
        return new User(mail,
                name,
                surname,
                encryptPassword.apply(password),
                address,
                age,
                gender,
                role
        );
    }
}
