package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.practicum.shareit.booking.BookingDates;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDetailsDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final UserService userService;
    private final BookingRepository bookingRepository;
    private final CommentRepository commentRepository;

    @Override
    @Transactional
    public ItemDto create(long ownerId, ItemDto input) {
        User owner = userService.findUser(ownerId);
        return ItemMapper.toItemDto(itemRepository.save(ItemMapper.toItem(input, owner)));
    }

    @Override
    @Transactional
    public ItemDto update(long ownerId, long itemId, ItemDto updates) {
        Item item = findItem(itemId);
        if (item.getOwner().getId() != ownerId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owner can update the item");
        }
        String name = updates.name() == null ? item.getName() : updates.name();
        String description = updates.description() == null ? item.getDescription() : updates.description();
        if (name.isBlank() || description.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name and description must not be blank");
        }
        item.setName(name);
        item.setDescription(description);
        if (updates.available() != null) {
            item.setAvailable(updates.available());
        }
        return ItemMapper.toItemDto(item);
    }

    @Override
    public ItemDetailsDto getById(Long userId, long itemId) {
        Item item = findItem(itemId);
        List<Long> ids = List.of(itemId);
        BookingDates dates = null;
        if (item.getOwner().getId().equals(userId)) {
            dates = bookingRepository.findBookingDates(ids, LocalDateTime.now()).stream().findFirst().orElse(null);
        }
        return ItemMapper.toItemDetailsDto(item, dates, commentRepository.findByItemIdInOrderByCreatedDesc(ids));
    }

    @Override
    public List<ItemDetailsDto> getByOwner(long ownerId) {
        userService.findUser(ownerId);
        List<Item> items = itemRepository.findByOwnerIdOrderById(ownerId);
        if (items.isEmpty()) {
            return List.of();
        }
        List<Long> ids = items.stream().map(Item::getId).toList();
        Map<Long, BookingDates> dates = bookingRepository.findBookingDates(ids, LocalDateTime.now()).stream()
                .collect(Collectors.toMap(BookingDates::getItemId, Function.identity()));
        Map<Long, List<Comment>> comments = commentRepository.findByItemIdInOrderByCreatedDesc(ids).stream()
                .collect(Collectors.groupingBy(comment -> comment.getItem().getId()));
        return items.stream()
                .map(item -> ItemMapper.toItemDetailsDto(item, dates.get(item.getId()),
                        comments.getOrDefault(item.getId(), List.of())))
                .toList();
    }

    @Override
    public List<ItemDto> search(String text) {
        if (text.isBlank()) {
            return List.of();
        }
        return itemRepository.search(text.strip()).stream()
                .map(ItemMapper::toItemDto)
                .toList();
    }

    @Override
    @Transactional
    public CommentDto addComment(long userId, long itemId, CommentDto input) {
        User author = userService.findUser(userId);
        Item item = findItem(itemId);
        LocalDateTime now = LocalDateTime.now();
        if (!bookingRepository.existsByItemIdAndBookerIdAndStatusAndEndLessThanEqual(
                itemId, userId, BookingStatus.APPROVED, now)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A completed booking is required");
        }
        Comment comment = new Comment(null, input.text(), item, author, now);
        return ItemMapper.toCommentDto(commentRepository.save(comment));
    }

    private Item findItem(long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found: " + itemId));
    }
}
