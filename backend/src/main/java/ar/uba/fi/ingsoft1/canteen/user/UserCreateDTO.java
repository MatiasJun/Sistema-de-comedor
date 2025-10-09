package ar.uba.fi.ingsoft1.canteen.user;

import jakarta.validation.constraints.*;

import java.util.function.Function;

public record UserCreateDTO(
        @Email String mail,
        @NotBlank String name,
        @NotBlank String surname,
        @NotBlank String address,
        @Min(18) @Max(100) int age,
        @NotNull Gender gender,
        @Size(min = 8, max = 20) String password,
        @NotNull Role role,
        @NotNull boolean verified
)  {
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
