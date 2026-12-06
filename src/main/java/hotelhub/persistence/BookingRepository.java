package hotelhub.persistence;

import hotelhub.model.Booking;
import hotelhub.model.DateRange;

import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    Optional<Booking> find(long id);

    List<Booking> findForRoom(int roomNumber);

    default boolean hasConflict(int roomNumber, DateRange dates, long excludedBookingId) {
        return findForRoom(roomNumber).stream()
                .filter(booking -> booking.id() != excludedBookingId)
                .filter(Booking::reservesDates)
                .anyMatch(booking -> booking.dates().overlaps(dates));
    }

    List<Booking> findAll();

    void save(Booking booking);

    void remove(long id);
}
