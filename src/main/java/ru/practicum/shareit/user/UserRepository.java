package ru.practicum.shareit.user;

import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
class UserRepository {
    private final Map<Long, User> users = new LinkedHashMap<>();
    private long nextId = 1;

    synchronized User save(User user) {
        if (user.getId() == null) {
            user.setId(nextId++);
        }
        users.put(user.getId(), user);
        return user;
    }

    synchronized Optional<User> findById(long userId) {
        return Optional.ofNullable(users.get(userId));
    }

    synchronized List<User> findAll() {
        return List.copyOf(users.values());
    }

    synchronized boolean existsByEmail(String email, Long excludedUserId) {
        return users.values().stream()
                .anyMatch(user -> !user.getId().equals(excludedUserId) && user.getEmail().equalsIgnoreCase(email));
    }

    synchronized boolean deleteById(long userId) {
        return users.remove(userId) != null;
    }
}
