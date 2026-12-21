package ru.practicum.shareit.user;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;

    @Transactional
    public UserDto create(UserDto input) {
        ensureEmailIsAvailable(input.email());
        return UserMapper.toUserDto(userRepository.save(UserMapper.toUser(input)));
    }

    @Transactional
    public UserDto update(long userId, UserDto input) {
        User user = findUser(userId);
        String name = input.name() == null ? user.getName() : input.name();
        String email = input.email() == null ? user.getEmail() : input.email();
        if (name.isBlank() || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name and email must not be blank");
        }
        if (!email.equalsIgnoreCase(user.getEmail())) {
            ensureEmailIsAvailable(email);
        }
        user.setName(name);
        user.setEmail(email);
        return UserMapper.toUserDto(user);
    }

    public UserDto getById(long userId) {
        return UserMapper.toUserDto(findUser(userId));
    }

    public List<UserDto> getAll() {
        return userRepository.findAll(Sort.by("id")).stream()
                .map(UserMapper::toUserDto)
                .toList();
    }

    @Transactional
    public void delete(long userId) {
        userRepository.delete(findUser(userId));
    }

    public User findUser(long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + userId));
    }

    private void ensureEmailIsAvailable(String email) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
    }
}
