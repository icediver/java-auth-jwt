package ru.coffeecoder.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.coffeecoder.user.repository.entity.User;

import java.util.Optional;

public interface UserRepository  extends JpaRepository<User, Integer> {
    Optional<User> findByLogin(String login);
    boolean existsByLogin(String login);        // добавить
    boolean existsByEmail(String email);        // добавить
}
