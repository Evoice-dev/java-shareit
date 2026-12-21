package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDetailsDto;
import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;

public interface ItemService {
    ItemDto create(long ownerId, ItemDto item);

    ItemDto update(long ownerId, long itemId, ItemDto updates);

    ItemDetailsDto getById(Long userId, long itemId);

    List<ItemDetailsDto> getByOwner(long ownerId);

    List<ItemDto> search(String text);

    CommentDto addComment(long userId, long itemId, CommentDto comment);
}
