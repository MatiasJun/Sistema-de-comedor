package ar.uba.fi.ingsoft1.canteen.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity(name = "users")
@NoArgsConstructor
public class User implements UserDetails, UserCredentials {


    @Id
    @GeneratedValue
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido;

    @Column(nullable = false)
    private String domicilio;

    @Setter
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String genero;

    @Column(nullable = false)
    private byte edad;

    @Getter
    @Setter
    @Column(nullable = false)
    private String role;

    public User(String mail, String nombre, String Apellido, String password, String domicilio, byte edad, String gender, String role) {
        this.username = mail;
        this.nombre = nombre;
        this.apellido = Apellido;
        this.password = password;
        this.domicilio = domicilio;
        this.genero = gender;
        this.edad = edad;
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
