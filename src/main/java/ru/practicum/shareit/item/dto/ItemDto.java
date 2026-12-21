package ru.practicum.shareit.item.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.practicum.shareit.validation.OnCreate;

public record ItemDto(
        Long id,
        @NotBlank(groups = OnCreate.class) @Size(max = 255) String name,
        @NotBlank(groups = OnCreate.class) String description,
        @NotNull(groups = OnCreate.class) Boolean available,
        @JsonProperty(access = JsonProperty.Access.READ_ONLY) Long requestId
) {
}
