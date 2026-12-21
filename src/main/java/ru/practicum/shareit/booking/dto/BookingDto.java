package ru.practicum.shareit.booking.dto;

import ru.practicum.shareit.booking.BookingStatus;

import java.time.LocalDateTime;

public record BookingDto(
        Long id,
        LocalDateTime start,
        LocalDateTime end,
        ItemInfo item,
        BookerInfo booker,
        BookingStatus status
) {
    public record ItemInfo(Long id, String name) {
    }

    public record BookerInfo(Long id) {
    }
}
