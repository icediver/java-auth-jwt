package ru.coffeecoder.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.coffeecoder.auth.domain.JwtRequest;
import ru.coffeecoder.auth.domain.JwtResponse;
import ru.coffeecoder.auth.domain.RefreshJwtRequest;
import ru.coffeecoder.auth.controller.dto.RegisterRequest;
import ru.coffeecoder.user.repository.UserRepository;
import ru.coffeecoder.auth.repository.VerificationTokenRepository;
import ru.coffeecoder.auth.service.AuthService;
import ru.coffeecoder.user.service.UserService;

@RestController
@RequestMapping("api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final VerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;

    public AuthController(AuthService authService, UserService userService, VerificationTokenRepository tokenRepository, UserRepository userRepository) {
        this.authService = authService;
        this.userService = userService;
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("login")
    public ResponseEntity<JwtResponse> login (@RequestBody JwtRequest authRequest) {
       final JwtResponse token = authService.login(authRequest);
        return ResponseEntity.ok(token);
    }

    @PostMapping("token")
    public ResponseEntity<JwtResponse> getNewAccessToken (@RequestBody RefreshJwtRequest request ) {
        final JwtResponse token = authService.getAccessToken(request.getRefreshToken());
        return ResponseEntity.ok(token);
    }

    @PostMapping("refresh")
    public ResponseEntity<JwtResponse> getNewRefreshToken(@RequestBody RefreshJwtRequest request) {
        final JwtResponse token = authService.refresh(request.getRefreshToken());
        return ResponseEntity.ok(token);
    }

    @PostMapping("register")
    public ResponseEntity<?> register( @RequestBody RegisterRequest registerRequest) {
        userService.register(registerRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body("Пользователь успешно зарегистрирован");
    }


}
