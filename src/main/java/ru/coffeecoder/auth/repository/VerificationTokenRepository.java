package ru.coffeecoder.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.coffeecoder.auth.repository.entity.VerificationToken;

import java.util.Optional;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    Optional<VerificationToken> findByToken(String token);
    void deleteByUser_Email(String email);
}
