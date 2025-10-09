package ar.uba.fi.ingsoft1.canteen.user.verification_token;

import ar.uba.fi.ingsoft1.canteen.user.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
public class VerificationTokenService {

    private final Long expiration;
    private final Integer byteSize;
    private final VerificationTokenRepository repository;

    public VerificationTokenService(
            @Value("${jwt.verification.expiration:86400000}") Long expiration, // default 24h
            @Value("${jwt.verification.bytes:32}") Integer byteSize,
            VerificationTokenRepository repository
    ) {
        this.expiration = expiration;
        this.byteSize = byteSize;
        this.repository = repository;
    }

    public VerificationToken createFor(User user) {
        String value = getRandomString();
        VerificationToken token = new VerificationToken(value, user, getExpirationFor(Instant.now()));
        repository.save(token);
        return token;
    }

    public Optional<VerificationToken> findByValue(String value) {
        return repository.findById(value)
                .filter(VerificationToken::isValid);
    }

    private String getRandomString() {
        SecureRandom random = new SecureRandom();
        byte[] randomBytes = new byte[this.byteSize];
        random.nextBytes(randomBytes);
        return new BigInteger(1, randomBytes).toString(32);
    }

    private Instant getExpirationFor(Instant reference) {
        return reference.plus(expiration, ChronoUnit.MILLIS);
    }
}
