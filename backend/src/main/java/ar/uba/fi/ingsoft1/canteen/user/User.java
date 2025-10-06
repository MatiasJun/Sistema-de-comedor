package ar.uba.fi.ingsoft1.canteen.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity(name = "users")
@NoArgsConstructor
@Data
@AllArgsConstructor
public class User implements UserDetails, UserCredentials {


    @Id
    @GeneratedValue
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String surname;

    @Column(nullable = false)
    private String address;

    @Setter
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    @Pattern(regexp = "^(M|F|Otro)$")
    private String gender;

    @Column(nullable = false)
    private int age;

    @Getter
    @Setter
    @Pattern(regexp = "^(ROLE_ADMIN|ROLE_USER)$")
    @Column(nullable = false)
    private String role;

    public User(String mail, String name, String surname, String password, String address, int age, String gender, String role) {
        this.username = mail;
        this.name = name;
        this.surname = surname;
        this.address = address;
        this.password = password;
        this.gender = gender;
        this.age = age;
        this.role = role;
    }

    @Override
    public String username() {
        return this.username;
    }

    @Override
    public String password() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    @Override
    public String getPassword() {
        return this.password;
    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }
}
