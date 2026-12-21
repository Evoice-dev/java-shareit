package ru.practicum.shareit.booking;

import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequestDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;

public final class BookingMapper {
    private BookingMapper() {
    }

    public static Booking toBooking(BookingRequestDto input, Item item, User booker) {
        return new Booking(null, input.start(), input.end(), item, booker, BookingStatus.WAITING);
    }

    public static BookingDto toBookingDto(Booking booking) {
        Item item = booking.getItem();
        return new BookingDto(booking.getId(), booking.getStart(), booking.getEnd(),
                new BookingDto.ItemInfo(item.getId(), item.getName()),
                new BookingDto.BookerInfo(booking.getBooker().getId()), booking.getStatus());
    }
}
