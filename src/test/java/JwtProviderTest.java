import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.coffeecoder.auth.provider.JwtProvider;
import ru.coffeecoder.user.repository.entity.User;
import ru.coffeecoder.user.repository.entity.UserRole;

import static org.assertj.core.api.Assertions.assertThat;

class JwtProviderTest {

    private JwtProvider jwtProvider;

    @BeforeEach
    void setUp() {
        String accessSecret = "c2VjcmV0S2V5Rm9yQWNjZXNzVG9rZW5XaGljaElzTG9uZ0Vub3VnaEZvclNIQU5vdA==";
        String refreshSecret = "c2VjcmV0S2V5Rm9yUmVmcmVzaFRva2VuV2hpY2hJc0xvbmdFbm91Z2hGb3JTSEFOb3Q=";
        jwtProvider = new JwtProvider(accessSecret, refreshSecret);
    }

    @Test
    void generateAndValidateAccessToken() {
        User user = new User();
        user.setLogin("testuser");
        user.setFirstName("Test");
        user.setRole(UserRole.USER);

        String token = jwtProvider.generateAccessToken(user);
        assertThat(token).isNotBlank();

        boolean isValid = jwtProvider.validateAccessToken(token);
        assertThat(isValid).isTrue();

        Claims claims = jwtProvider.getAccessClaims(token);
        assertThat(claims.getSubject()).isEqualTo("testuser");
        assertThat(claims.get("role", String.class)).isEqualTo("USER");
        assertThat(claims.get("firstName", String.class)).isEqualTo("Test");
    }

    @Test
    void invalidToken_shouldReturnFalse() {
        // Генерируем реальный токен
        User user = new User();
        user.setLogin("test");
        user.setRole(UserRole.USER);
        String realToken = jwtProvider.generateAccessToken(user);
        // Портим его (меняем последний символ)
        String invalidToken = realToken.substring(0, realToken.length() - 1) + "X";

        boolean isValid = jwtProvider.validateAccessToken(invalidToken);
        assertThat(isValid).isFalse();
    }
}