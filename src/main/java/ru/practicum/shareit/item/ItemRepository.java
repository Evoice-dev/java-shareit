package ru.practicum.shareit.item;

import org.springframework.stereotype.Repository;
import ru.practicum.shareit.item.model.Item;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ItemRepository {
    private final Map<Long, Item> items = new LinkedHashMap<>();
    private long nextId = 1;

    synchronized Item save(Item item) {
        if (item.getId() == null) {
            item.setId(nextId++);
        }
        items.put(item.getId(), item);
        return item;
    }

    synchronized Optional<Item> findById(long itemId) {
        return Optional.ofNullable(items.get(itemId));
    }

    synchronized List<Item> findAll() {
        return List.copyOf(items.values());
    }

    public synchronized void deleteAllByOwnerId(long ownerId) {
        items.values().removeIf(item -> item.getOwner().getId() == ownerId);
    }
}
