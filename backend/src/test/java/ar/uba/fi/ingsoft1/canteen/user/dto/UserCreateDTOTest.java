package ar.uba.fi.ingsoft1.canteen.user.dto;

import ar.uba.fi.ingsoft1.canteen.user.Gender;
import ar.uba.fi.ingsoft1.canteen.user.Role;
import ar.uba.fi.ingsoft1.canteen.user.UserCreateDTO;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static ar.uba.fi.ingsoft1.canteen.ValidationTestUtils.*;

class UserCreateDTOTest {


    @Test
    void shouldBeValidWhenAllFieldsAreCorrect() {
        assertValid(createValidUser());
    }

    @Nested
    class MailValidation {
        @Test
        void shouldFailWhenEmailIsInvalid() {
            var dto = createValidUser().withMail("not-an-email");
            assertInvalidField(dto, "mail");
        }

        @Test
        void shouldFailWhenEmailIsNull() {
            var dto = createValidUser().withMail(null);
            assertInvalidField(dto, "mail");
        }
    }

    @Nested
    class RequiredFieldsValidation {
        @Test
        void shouldFailWhenNameIsBlank() {
            var dto = createValidUser().withName("   ");
            assertInvalidField(dto, "name");
        }

        @Test
        void shouldFailWhenSurnameIsBlank() {
            var dto = createValidUser().withSurname("");
            assertInvalidField(dto, "surname");
        }

        @Test
        void shouldFailWhenAddressIsBlank() {
            var dto = createValidUser().withAddress(" ");
            assertInvalidField(dto, "address");
        }

        @Test
        void shouldFailWhenGenderIsNull() {
            var dto = createValidUser().withGender(null);
            assertInvalidField(dto, "gender");
        }

        @Test
        void shouldFailWhenRoleIsNull() {
            var dto = createValidUser().withRole(null);
            assertInvalidField(dto, "role");
        }
    }

    @Nested
    class AgeValidation {
        @Test
        void shouldFailWhenUnder18() {
            var dto = createValidUser().withAge(17);
            assertInvalidField(dto, "age");
        }

        @Test
        void shouldFailWhenOver100() {
            var dto = createValidUser().withAge(101);
            assertInvalidField(dto, "age");
        }
    }

    @Nested
    class PasswordValidation {
        @Test
        void shouldFailWhenTooShort() {
            var dto = createValidUser().withPassword("1234567");
            assertInvalidField(dto, "password");
        }

        @Test
        void shouldFailWhenTooLong() {
            var dto = createValidUser().withPassword("a".repeat(21));
            assertInvalidField(dto, "password");
        }
    }

    @Test
    void shouldBuildUserWithEncryptedPassword() {
        var dto = createValidUser().withoutChanges();
        var user = dto.asUser(p -> "ENC(" + p + ")");

        assertValid(dto);
        org.assertj.core.api.Assertions.assertThat(user.getPassword())
                .isEqualTo("ENC(password123)");
    }

    private record UserCreateDTOBuilder(UserCreateDTO dto) {
        UserCreateDTO withoutChanges(){return dto; }
        UserCreateDTO withMail(String mail) { return new UserCreateDTO(mail, dto.name(), dto.surname(), dto.address(), dto.age(), dto.gender(), dto.password(), dto.role()); }
        UserCreateDTO withName(String name) { return new UserCreateDTO(dto.mail(), name, dto.surname(), dto.address(), dto.age(), dto.gender(), dto.password(), dto.role()); }
        UserCreateDTO withSurname(String surname) { return new UserCreateDTO(dto.mail(), dto.name(), surname, dto.address(), dto.age(), dto.gender(), dto.password(), dto.role()); }
        UserCreateDTO withAddress(String address) { return new UserCreateDTO(dto.mail(), dto.name(), dto.surname(), address, dto.age(), dto.gender(), dto.password(), dto.role()); }
        UserCreateDTO withAge(int age) { return new UserCreateDTO(dto.mail(), dto.name(), dto.surname(), dto.address(), age, dto.gender(), dto.password(), dto.role()); }
        UserCreateDTO withGender(Gender gender) { return new UserCreateDTO(dto.mail(), dto.name(), dto.surname(), dto.address(), dto.age(), gender, dto.password(), dto.role()); }
        UserCreateDTO withPassword(String password) { return new UserCreateDTO(dto.mail(), dto.name(), dto.surname(), dto.address(), dto.age(), dto.gender(), password, dto.role()); }
        UserCreateDTO withRole(Role role) { return new UserCreateDTO(dto.mail(), dto.name(), dto.surname(), dto.address(), dto.age(), dto.gender(), dto.password(), role); }
    }

    private static UserCreateDTOBuilder createValidUser() {
        return new UserCreateDTOBuilder(new UserCreateDTO(
                "valid@mail.com",
                "Juan",
                "Perez",
                "Calle Falsa 123",
                25,
                Gender.MALE,
                "password123",
                Role.STUDENT
        ));
    }
}
