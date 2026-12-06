package hotelhub.persistence;

import hotelhub.model.Booking;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryBookingRepository implements BookingRepository {
    private final Map<Long, Booking> bookings = new LinkedHashMap<>();

    @Override
    public Optional<Booking> find(long id) {
        return Optional.ofNullable(bookings.get(id));
    }

    @Override
    public List<Booking> findForRoom(int roomNumber) {
        return bookings.values().stream()
                .filter(booking -> booking.room().number() == roomNumber)
                .toList();
    }

    @Override
    public List<Booking> findAll() {
        return List.copyOf(bookings.values());
    }

    @Override
    public void save(Booking booking) {
        bookings.put(booking.id(), booking);
    }

    @Override
    public void remove(long id) {
        bookings.remove(id);
    }
}
