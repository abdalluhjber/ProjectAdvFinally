package hotelhub.application;

import hotelhub.error.InvalidBookingException;
import hotelhub.model.DateRange;
import hotelhub.model.Extra;
import hotelhub.model.Guest;

import java.util.Set;

public record BookingRequest(Guest guest, int roomNumber, DateRange dates, Set<Extra> extras,
                             String specialRequests) {
    public BookingRequest {
        if (guest == null || roomNumber <= 0 || dates == null || extras == null) {
            throw new InvalidBookingException("Guest, room, dates and extras are required.");
        }
        extras = Set.copyOf(extras);
        specialRequests = specialRequests == null ? "" : specialRequests.strip();
    }
}
