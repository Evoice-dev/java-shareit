package ru.practicum.shareit.item.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ru.practicum.shareit.validation.OnCreate;

public record ItemDto(
        Long id,
        @NotBlank(groups = OnCreate.class) String name,
        @NotBlank(groups = OnCreate.class) String description,
        @NotNull(groups = OnCreate.class) Boolean available,
        @JsonProperty(access = JsonProperty.Access.READ_ONLY) Long requestId
) {
}
