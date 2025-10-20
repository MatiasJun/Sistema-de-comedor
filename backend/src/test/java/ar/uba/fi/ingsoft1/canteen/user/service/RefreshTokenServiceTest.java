package ar.uba.fi.ingsoft1.canteen.user.service;

import ar.uba.fi.ingsoft1.canteen.user.User;
import ar.uba.fi.ingsoft1.canteen.user.refresh_token.RefreshToken;
import ar.uba.fi.ingsoft1.canteen.user.refresh_token.RefreshTokenRepository;
import ar.uba.fi.ingsoft1.canteen.user.refresh_token.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class RefreshTokenServiceTest {

    private RefreshTokenRepository repository;
    private RefreshTokenService service;

    @BeforeEach
    void setup() {
        repository = mock(RefreshTokenRepository.class);
        service = new RefreshTokenService(
                1000L, // expiración en ms
                16,    // byteSize
                repository
        );
    }

    @Test
    void createForShouldGenerateTokenAndSave() {
        User user = mock(User.class);

        RefreshToken token = service.createFor(user);

        assertThat(token.user()).isEqualTo(user);
        assertThat(token.value()).isNotNull();
        assertThat(token.isValid()).isTrue();

        verify(repository).save(token);
    }

    @Test
    void findByValueShouldReturnValidTokenAndDeleteIt() {
        User user = mock(User.class);
        RefreshToken token = mock(RefreshToken.class);
        when(repository.findById("abc")).thenReturn(Optional.of(token));
        when(token.isValid()).thenReturn(true);

        Optional<RefreshToken> result = service.findByValue("abc");

        assertThat(result).contains(token);
        verify(repository).delete(token);
    }

    @Test
    void findByValueShouldReturnEmptyIfTokenInvalid() {
        RefreshToken token = mock(RefreshToken.class);
        when(repository.findById("abc")).thenReturn(Optional.of(token));
        when(token.isValid()).thenReturn(false);

        Optional<RefreshToken> result = service.findByValue("abc");

        assertThat(result).isEmpty();
        verify(repository).delete(token);
    }

    @Test
    void deleteByValueShouldCallRepositoryDeleteById() {
        service.deleteByValue("token123");
        verify(repository).deleteById("token123");
    }

    @Test
    void getRandomStringShouldReturnNonEmptyString() {
        String s = service.getRandomString();
        assertThat(s).isNotEmpty();
    }

    @Test
    void getExpirationForShouldReturnFutureInstant() {
        Instant now = Instant.now();
        Instant expiration = service.getExpirationFor(now);
        assertThat(expiration).isAfter(now);
    }
}
