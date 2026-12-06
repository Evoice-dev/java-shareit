package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;

public interface ItemService {
    ItemDto create(long ownerId, ItemDto item);

    ItemDto update(long ownerId, long itemId, ItemDto updates);

    ItemDto getById(long itemId);

    List<ItemDto> getByOwner(long ownerId);

    List<ItemDto> search(String text);
}
