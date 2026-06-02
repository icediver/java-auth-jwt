
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.coffeecoder.auth.controller.dto.RegisterRequest;
import ru.coffeecoder.auth.exception.AuthException;
import ru.coffeecoder.auth.repository.VerificationTokenRepository;
import ru.coffeecoder.auth.repository.entity.VerificationToken;
import ru.coffeecoder.auth.service.EmailService;
import ru.coffeecoder.user.repository.UserRepository;
import ru.coffeecoder.user.repository.entity.User;
import ru.coffeecoder.user.service.UserService;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private VerificationTokenRepository tokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailService emailService;  // если используется

    @InjectMocks
    private UserService userService;

    private RegisterRequest request;

    @BeforeEach
    void setUp() {
        request = new RegisterRequest();
        request.setLogin("testuser");
        request.setPassword("password123");
        request.setEmail("test@example.com");
        request.setFirstName("Test");
        request.setLastName("User");
    }

    @Test
    void register_duplicateLogin_throwsException() {
        when(userRepository.findByLogin("testuser")).thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> userService.register(request))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Пользователь с таким логином уже существует");

        verify(userRepository, never()).save(any());
        verify(tokenRepository, never()).save(any());
        verify(emailService, never()).sendVerificationEmail(any(), any(), any());
    }

   /* @Test
    void register_duplicateEmail_throwsException() {
        when(userRepository.existsByLogin("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(request))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Email уже зарегистрирован");

        verify(userRepository, never()).save(any());
    }*/

    @Test
    void register_success() {
        when(userRepository.findByLogin("testuser")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        // tokenRepository.save возвращает сохранённый токен
        VerificationToken dummyToken = new VerificationToken();
        when(tokenRepository.save(any(VerificationToken.class))).thenReturn(dummyToken);

        // emailService.sendVerificationEmail – void, doNothing допустимо
        doNothing().when(emailService).sendVerificationEmail(any(), any(), any());

        userService.register(request);

        verify(userRepository).save(any(User.class));
        verify(tokenRepository).save(any(VerificationToken.class));
        verify(emailService).sendVerificationEmail(eq("test@example.com"), any(), any());
    }
}