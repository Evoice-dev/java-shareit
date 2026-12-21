package ru.practicum.shareit.booking.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record BookingRequestDto(
        @NotNull Long itemId,
        @NotNull LocalDateTime start,
        @NotNull @Future LocalDateTime end
) {
}
