package ar.uba.fi.ingsoft1.canteen.user.verification_token;

import ar.uba.fi.ingsoft1.canteen.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter @Setter
public class VerificationToken {

    @Id
    private String value;

    @ManyToOne(optional = false)
    private User user;

    private Instant expiration;

    public boolean isValid() {
        return Instant.now().isBefore(expiration);
    }
}
