package ru.practicum.shareit.item.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ItemDetailsDto(
        Long id,
        String name,
        String description,
        boolean available,
        Long requestId,
        LocalDateTime lastBooking,
        LocalDateTime nextBooking,
        List<CommentDto> comments
) {
}
