package ru.practicum.shareit.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import ru.practicum.shareit.validation.OnCreate;

public record UserDto(
        Long id,
        @NotBlank(groups = OnCreate.class) String name,
        @Email @NotBlank(groups = OnCreate.class) String email
) {
}
