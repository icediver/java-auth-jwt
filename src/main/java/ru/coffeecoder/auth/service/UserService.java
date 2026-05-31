package ru.coffeecoder.auth.service;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.coffeecoder.auth.entity.User;
import ru.coffeecoder.auth.entity.UserRole;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final List<User> users;

    public UserService() {
        this.users = List.of(
                new User("anton", "1234", "Антон", "Иванов", Collections.singleton(UserRole.USER)),
                new User("ivan", "12345", "Сергей", "Петров", Collections.singleton(UserRole.ADMIN))
        );
    }

    public Optional<User> getByLogin(@NonNull String login) {

        return users.stream()
                .filter(user -> login.equals(user.getLogin()))
                .findFirst();
    }
}
