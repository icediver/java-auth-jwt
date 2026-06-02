import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import ru.coffeecoder.auth.domain.JwtRequest;
import ru.coffeecoder.auth.domain.JwtResponse;
import ru.coffeecoder.auth.exception.AuthException;
import ru.coffeecoder.auth.provider.JwtProvider;
import ru.coffeecoder.auth.service.AuthService;
import ru.coffeecoder.user.repository.entity.User;
import ru.coffeecoder.user.repository.entity.UserRole;
import ru.coffeecoder.user.service.UserService;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private JwtProvider jwtProvider;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private JwtRequest loginRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setLogin("testuser");
        testUser.setPassword("encodedPass");
        testUser.setEmailConfirmed(true);
        testUser.setRole(UserRole.USER);

        loginRequest = new JwtRequest();
        loginRequest.setLogin("testuser");
        loginRequest.setPassword("rawPassword");
    }

    @Test
    public void login_success() {
        when(userService.getByLogin("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("rawPassword", "encodedPass")).thenReturn(true);
        when(jwtProvider.generateAccessToken(testUser)).thenReturn("access.token");
        when(jwtProvider.generateRefreshToken(testUser)).thenReturn("refresh.token");

        JwtResponse response = authService.login(loginRequest);

        assertThat(response.getAccessToken()).isEqualTo("access.token");
        assertThat(response.getRefreshToken()).isEqualTo("refresh.token");
        verify(userService).getByLogin("testuser");
        verify(jwtProvider).generateAccessToken(testUser);
        verify(jwtProvider).generateRefreshToken(testUser);
    }

    @Test
    public void login_userNotFound() {
        when(userService.getByLogin("testuser")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Пользователь не найден");
    }

    @Test
    public void login_wrongPassword() {
        when(userService.getByLogin("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("rawPassword", "encodedPass")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Неправильный пароль");
    }

    @Test
    void login_emailNotConfirmed() {
        testUser.setEmailConfirmed(false);
        when(userService.getByLogin("testuser")).thenReturn(Optional.of(testUser));
       /* when(passwordEncoder.matches("rawPassword", "encodedPass")).thenReturn(true);
        // Обратите внимание: нет вызовов jwtProvider в этом тесте, так что удалите лишние stubbing'и*/

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Email не подтвержден");
    }

    @Test
    void getAccessToken_validRefreshToken() {
        String refreshToken = "valid.refresh.token";
        String login = "testuser";

        // Кладём в refreshStorage запись с логином и refresh-токеном
        Map<String, String> refreshStorage = (Map<String, String>) ReflectionTestUtils.getField(authService, "refreshStorage");
        refreshStorage.put(login, refreshToken);

        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn(login);
        when(jwtProvider.validateRefreshToken(refreshToken)).thenReturn(true);
        when(jwtProvider.getRefreshClaims(refreshToken)).thenReturn(claims);
        when(userService.getByLogin(login)).thenReturn(Optional.of(testUser));
        when(jwtProvider.generateAccessToken(testUser)).thenReturn("new.access.token");

        JwtResponse response = authService.getAccessToken(refreshToken);

        assertThat(response.getAccessToken()).isEqualTo("new.access.token");
        assertThat(response.getRefreshToken()).isNull();
    }

    @Test
    public void getAccessToken_invalidRefreshToken() {
        when(jwtProvider.validateRefreshToken("invalid.token")).thenReturn(false);

        JwtResponse response = authService.getAccessToken("invalid.token");

        assertThat(response.getAccessToken()).isNull();
        assertThat(response.getRefreshToken()).isNull();
    }
}
