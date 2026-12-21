package ru.practicum.shareit.booking;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequestDto;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final ItemRepository itemRepository;
    private final UserService userService;

    @Override
    @Transactional
    public BookingDto create(long userId, BookingRequestDto input) {
        if (input.start().isBefore(LocalDateTime.now().withNano(0))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start cannot be in the past");
        }
        if (!input.start().isBefore(input.end())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start must be before end");
        }
        User booker = userService.findUser(userId);
        Item item = itemRepository.findById(input.itemId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found: " + input.itemId()));
        if (item.getOwner().getId() == userId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Owner cannot book their own item");
        }
        if (!item.isAvailable()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Item is not available");
        }
        Booking booking = BookingMapper.toBooking(input, item, booker);
        return BookingMapper.toBookingDto(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingDto approve(long userId, long bookingId, boolean approved) {
        Booking booking = findBooking(bookingId);
        if (booking.getItem().getOwner().getId() != userId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owner can approve a booking");
        }
        if (booking.getStatus() != BookingStatus.WAITING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking has already been processed");
        }
        booking.setStatus(approved ? BookingStatus.APPROVED : BookingStatus.REJECTED);
        return BookingMapper.toBookingDto(booking);
    }

    @Override
    public BookingDto getById(long userId, long bookingId) {
        Booking booking = findBooking(bookingId);
        if (booking.getBooker().getId() != userId && booking.getItem().getOwner().getId() != userId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Booking is private");
        }
        return BookingMapper.toBookingDto(booking);
    }

    @Override
    public List<BookingDto> getByBooker(long userId, BookingState state) {
        return getBookings(userId, state, false);
    }

    @Override
    public List<BookingDto> getByOwner(long ownerId, BookingState state) {
        return getBookings(ownerId, state, true);
    }

    private List<BookingDto> getBookings(long userId, BookingState state, boolean owner) {
        userService.findUser(userId);
        return bookingRepository.findBookings(userId, owner, state.name(), LocalDateTime.now()).stream()
                .map(BookingMapper::toBookingDto)
                .toList();
    }

    private Booking findBooking(long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found: " + bookingId));
    }
}
