package ru.practicum.shareit.user;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.practicum.shareit.item.ItemRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;

    public UserDto create(UserDto input) {
        synchronized (userRepository) {
            ensureEmailIsAvailable(input.email(), null);
            return UserMapper.toUserDto(userRepository.save(UserMapper.toUser(input)));
        }
    }

    public UserDto update(long userId, UserDto input) {
        synchronized (userRepository) {
            User current = findUser(userId);
            String name = input.name() == null ? current.getName() : input.name();
            String email = input.email() == null ? current.getEmail() : input.email();
            if (name.isBlank() || email.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name and email must not be blank");
            }
            ensureEmailIsAvailable(email, userId);
            return UserMapper.toUserDto(userRepository.save(new User(userId, name, email)));
        }
    }

    public UserDto getById(long userId) {
        return UserMapper.toUserDto(findUser(userId));
    }

    public List<UserDto> getAll() {
        return userRepository.findAll().stream()
                .map(UserMapper::toUserDto)
                .toList();
    }

    public void delete(long userId) {
        synchronized (itemRepository) {
            if (!userRepository.deleteById(userId)) {
                throw userNotFound(userId);
            }
            itemRepository.deleteAllByOwnerId(userId);
        }
    }

    public User findUser(long userId) {
        return userRepository.findById(userId).orElseThrow(() -> userNotFound(userId));
    }

    private void ensureEmailIsAvailable(String email, Long excludedUserId) {
        if (userRepository.existsByEmail(email, excludedUserId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
    }

    private ResponseStatusException userNotFound(long userId) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + userId);
    }
}
