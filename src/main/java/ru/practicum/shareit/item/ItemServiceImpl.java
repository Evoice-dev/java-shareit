package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserService;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final UserService userService;

    @Override
    public ItemDto create(long ownerId, ItemDto input) {
        synchronized (itemRepository) {
            User owner = userService.findUser(ownerId);
            return ItemMapper.toItemDto(itemRepository.save(ItemMapper.toItem(input, owner)));
        }
    }

    @Override
    public ItemDto update(long ownerId, long itemId, ItemDto updates) {
        synchronized (itemRepository) {
            Item current = findItem(itemId);
            if (current.getOwner().getId() != ownerId) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owner can update the item");
            }
            String name = updates.name() == null ? current.getName() : updates.name();
            String description = updates.description() == null ? current.getDescription() : updates.description();
            if (name.isBlank() || description.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name and description must not be blank");
            }
            boolean available = updates.available() == null ? current.isAvailable() : updates.available();
            Item updated = new Item(itemId, name, description, available, current.getOwner(), current.getRequest());
            return ItemMapper.toItemDto(itemRepository.save(updated));
        }
    }

    @Override
    public ItemDto getById(long itemId) {
        return ItemMapper.toItemDto(findItem(itemId));
    }

    @Override
    public List<ItemDto> getByOwner(long ownerId) {
        synchronized (itemRepository) {
            userService.findUser(ownerId);
            return itemRepository.findAll().stream()
                    .filter(item -> item.getOwner().getId() == ownerId)
                    .map(ItemMapper::toItemDto)
                    .toList();
        }
    }

    @Override
    public List<ItemDto> search(String text) {
        if (text.isBlank()) {
            return List.of();
        }
        String query = text.strip().toLowerCase(Locale.ROOT);
        return itemRepository.findAll().stream()
                .filter(Item::isAvailable)
                .filter(item -> item.getName().toLowerCase(Locale.ROOT).contains(query)
                        || item.getDescription().toLowerCase(Locale.ROOT).contains(query))
                .map(ItemMapper::toItemDto)
                .toList();
    }

    private Item findItem(long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found: " + itemId));
    }
}
