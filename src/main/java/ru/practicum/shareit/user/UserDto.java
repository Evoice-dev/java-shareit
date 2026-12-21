package ru.practicum.shareit.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.practicum.shareit.validation.OnCreate;

public record UserDto(
        Long id,
        @NotBlank(groups = OnCreate.class) @Size(max = 255) String name,
        @Email @NotBlank(groups = OnCreate.class) @Size(max = 512) String email
) {
}
