package ru.practicum.shareit.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("""
            select b from Booking b join fetch b.item i
            where ((:owner = true and i.owner.id = :userId)
                or (:owner = false and b.booker.id = :userId))
            and (:state = 'ALL'
                or (:state = 'CURRENT' and b.start <= :now and b.end > :now)
                or (:state = 'PAST' and b.end <= :now)
                or (:state = 'FUTURE' and b.start > :now)
                or (:state = 'WAITING' and b.status = 'WAITING')
                or (:state = 'REJECTED' and b.status = 'REJECTED'))
            order by b.start desc, b.id desc
            """)
    List<Booking> findBookings(long userId, boolean owner, String state, LocalDateTime now);

    @Query("""
            select b.item.id as itemId,
                max(case when b.start <= :now then b.start end) as lastBooking,
                min(case when b.start > :now then b.start end) as nextBooking
            from Booking b
            where b.item.id in :itemIds and b.status = 'APPROVED'
            group by b.item.id
            """)
    List<BookingDates> findBookingDates(List<Long> itemIds, LocalDateTime now);

    boolean existsByItemIdAndBookerIdAndStatusAndEndLessThanEqual(
            long itemId, long bookerId, BookingStatus status, LocalDateTime now);
}
