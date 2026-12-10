package hotelhub.notification;

import hotelhub.model.BookingStatus;
import hotelhub.model.Guest;

import java.time.Instant;
import java.util.Optional;

public record BookingEvent(long bookingId, Guest guest, int roomNumber, BookingAction action,
                           EventOrigin origin, Optional<BookingStatus> from, Optional<BookingStatus> to,
                           Instant occurredAt) {
    public String describe() {
        return "Booking #" + bookingId + " " + origin + " " + action + ": "
                + from.map(BookingStatus::name).orElse("no booking") + " -> "
                + to.map(BookingStatus::name).orElse("no booking");
    }
}