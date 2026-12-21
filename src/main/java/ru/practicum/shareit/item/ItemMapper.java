package ru.practicum.shareit.item;

import ru.practicum.shareit.booking.BookingDates;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDetailsDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;

import java.util.List;

public final class ItemMapper {
    private ItemMapper() {
    }

    public static ItemDto toItemDto(Item item) {
        Long requestId = item.getRequest() == null ? null : item.getRequest().getId();
        return new ItemDto(item.getId(), item.getName(), item.getDescription(), item.isAvailable(), requestId);
    }

    public static Item toItem(ItemDto item, User owner) {
        return new Item(null, item.name(), item.description(), item.available(), owner, null);
    }

    public static ItemDetailsDto toItemDetailsDto(Item item, BookingDates dates, List<Comment> comments) {
        Long requestId = item.getRequest() == null ? null : item.getRequest().getId();
        return new ItemDetailsDto(item.getId(), item.getName(), item.getDescription(), item.isAvailable(), requestId,
                dates == null ? null : dates.getLastBooking(),
                dates == null ? null : dates.getNextBooking(),
                comments.stream().map(ItemMapper::toCommentDto).toList());
    }

    public static CommentDto toCommentDto(Comment comment) {
        return new CommentDto(comment.getId(), comment.getText(), comment.getAuthor().getName(), comment.getCreated());
    }
}
