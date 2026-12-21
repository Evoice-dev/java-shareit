package ru.practicum.shareit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingService;
import ru.practicum.shareit.booking.BookingState;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequestDto;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDetailsDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class BookingTests {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private BookingService bookingService;
    @Autowired
    private ItemService itemService;

    private User owner;
    private User booker;
    private Item item;
    private final LocalDateTime now = LocalDateTime.now().withNano(0);

    @BeforeEach
    void setUp() {
        owner = userRepository.save(new User(null, "Ivan", "ivan@example.com"));
        booker = userRepository.save(new User(null, "Anna", "anna@example.com"));
        item = itemRepository.save(new Item(null, "Drill", "Cordless drill", true, owner, null));
    }

    @Test
    void onlyOwnerCanDecideAndOnlyOnce() {
        BookingRequestDto request = new BookingRequestDto(item.getId(), now.plusDays(1), now.plusDays(2));
        BookingDto booking = bookingService.create(booker.getId(), request);
        assertThat(booking.status()).isEqualTo(BookingStatus.WAITING);

        ResponseStatusException forbidden = assertThrows(ResponseStatusException.class,
                () -> bookingService.approve(booker.getId(), booking.id(), true));
        assertThat(forbidden.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        BookingDto rejected = bookingService.approve(owner.getId(), booking.id(), false);
        assertThat(rejected.status()).isEqualTo(BookingStatus.REJECTED);
        ResponseStatusException repeated = assertThrows(ResponseStatusException.class,
                () -> bookingService.approve(owner.getId(), booking.id(), true));
        assertThat(repeated.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void filtersBookingsForBookerAndOwnerInDescendingOrder() {
        Booking past = saveBooking(-4, -3, BookingStatus.APPROVED);
        Booking current = saveBooking(-1, 1, BookingStatus.APPROVED);
        Booking waiting = saveBooking(2, 3, BookingStatus.WAITING);
        Booking rejected = saveBooking(4, 5, BookingStatus.REJECTED);

        for (BookingState state : BookingState.values()) {
            assertThat(bookingService.getByOwner(owner.getId(), state))
                    .isEqualTo(bookingService.getByBooker(booker.getId(), state));
        }
        assertThat(bookingService.getByBooker(owner.getId(), BookingState.ALL)).isEmpty();
        assertThat(bookingService.getByOwner(booker.getId(), BookingState.ALL)).isEmpty();
        assertThat(bookingService.getByBooker(booker.getId(), BookingState.ALL))
                .extracting(BookingDto::id).containsExactly(rejected.getId(), waiting.getId(), current.getId(), past.getId());
        assertThat(bookingService.getByBooker(booker.getId(), BookingState.PAST))
                .extracting(BookingDto::id).containsExactly(past.getId());
        assertThat(bookingService.getByBooker(booker.getId(), BookingState.CURRENT))
                .extracting(BookingDto::id).containsExactly(current.getId());
        assertThat(bookingService.getByBooker(booker.getId(), BookingState.FUTURE))
                .extracting(BookingDto::id).containsExactly(rejected.getId(), waiting.getId());
        assertThat(bookingService.getByOwner(owner.getId(), BookingState.WAITING))
                .extracting(BookingDto::id).containsExactly(waiting.getId());
        assertThat(bookingService.getByOwner(owner.getId(), BookingState.REJECTED))
                .extracting(BookingDto::id).containsExactly(rejected.getId());
    }

    @Test
    void onlyOwnerSeesNearestApprovedBookings() {
        saveBooking(-8, -7, BookingStatus.APPROVED);
        Booking last = saveBooking(-4, -3, BookingStatus.APPROVED);
        saveBooking(-2, -1, BookingStatus.REJECTED);
        saveBooking(1, 2, BookingStatus.WAITING);
        Booking next = saveBooking(3, 4, BookingStatus.APPROVED);
        saveBooking(5, 6, BookingStatus.APPROVED);

        ItemDetailsDto details = itemService.getByOwner(owner.getId()).getFirst();
        assertThat(details.lastBooking()).isEqualTo(last.getStart());
        assertThat(details.nextBooking()).isEqualTo(next.getStart());
        assertThat(itemService.getById(owner.getId(), item.getId())).isEqualTo(details);
        ItemDetailsDto publicItem = itemService.getById(booker.getId(), item.getId());
        assertThat(publicItem.lastBooking()).isNull();
        assertThat(publicItem.nextBooking()).isNull();
    }

    @Test
    void commentRequiresCompletedApprovedBookingForThisItem() {
        saveBooking(-5, -4, BookingStatus.REJECTED);
        saveBooking(-1, 1, BookingStatus.APPROVED);
        CommentDto input = new CommentDto(null, "Great", null, null);
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> itemService.addComment(booker.getId(), item.getId(), input));
        assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        saveBooking(-3, -2, BookingStatus.APPROVED);
        CommentDto comment = itemService.addComment(booker.getId(), item.getId(), input);
        assertThat(comment.authorName()).isEqualTo(booker.getName());
        assertThat(itemService.getById(booker.getId(), item.getId()).comments()).containsExactly(comment);
        assertThat(itemService.getByOwner(owner.getId()).getFirst().comments()).containsExactly(comment);
    }

    @Test
    void otherUsersCannotReadBooking() {
        Booking booking = saveBooking(1, 2, BookingStatus.WAITING);
        User other = userRepository.save(new User(null, "Denis", "denis@example.com"));
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> bookingService.getById(other.getId(), booking.getId()));
        assertThat(error.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void bookingCannotStartInThePast() {
        BookingRequestDto request = new BookingRequestDto(item.getId(), now.minusSeconds(1), now.plusDays(1));
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> bookingService.create(booker.getId(), request));
        assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private Booking saveBooking(int start, int end, BookingStatus status) {
        return bookingRepository.save(new Booking(null, now.plusDays(start), now.plusDays(end), item, booker, status));
    }
}
