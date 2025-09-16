package ru.yandex.practicum.catsgram.controller;

import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.catsgram.exception.ConditionsNotMetException;
import ru.yandex.practicum.catsgram.exception.DuplicatedDataException;
import ru.yandex.practicum.catsgram.exception.NotFoundException;
import ru.yandex.practicum.catsgram.model.User;

import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    private final Map<Long, User> users = new HashMap<>();
    private final Map<String, Long> emailToIdMap = new HashMap<>();
    private long nextId = 1;

    @GetMapping
    public Collection<User> findAll() {
        return users.values();
    }

    @PostMapping
    public User create(@RequestBody Map<String, Object> userData) {

        String email = (String) userData.get("email");
        if (email == null || email.isBlank()) {
            throw new ConditionsNotMetException("Имейл должен быть указан");
        }

        if (emailToIdMap.containsKey(email)) {
            throw new DuplicatedDataException("Этот имейл уже используется");
        }

        User user = new User();
        user.setId(getNextId());
        user.setEmail(email);
        user.setUsername((String) userData.get("username"));
        user.setPassword((String) userData.get("password"));
        user.setRegistrationDate(Instant.now());

        users.put(user.getId(), user);
        emailToIdMap.put(user.getEmail(), user.getId());

        return user;
    }

    @PutMapping
    public User update(@RequestBody Map<String, Object> userData) {

        Integer id = (Integer) userData.get("id");
        if (id == null) {
            throw new ConditionsNotMetException("Id должен быть указан");
        }

        long userId = id.longValue();
        if (!users.containsKey(userId)) {
            throw new NotFoundException("Пользователь с id = " + userId + " не найден");
        }

        User existingUser = users.get(userId);

        String newEmail = (String) userData.get("email");
        if (newEmail != null && !newEmail.equals(existingUser.getEmail())) {
            if (emailToIdMap.containsKey(newEmail)) {
                throw new DuplicatedDataException("Этот имейл уже используется");
            }

            emailToIdMap.remove(existingUser.getEmail());
            existingUser.setEmail(newEmail);
            emailToIdMap.put(newEmail, userId);
        }

        String username = (String) userData.get("username");
        if (username != null) {
            existingUser.setUsername(username);
        }

        String password = (String) userData.get("password");
        if (password != null) {
            existingUser.setPassword(password);
        }

        return existingUser;
    }

    private long getNextId() {
        long currentMaxId = users.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);
        return ++currentMaxId;
    }
}