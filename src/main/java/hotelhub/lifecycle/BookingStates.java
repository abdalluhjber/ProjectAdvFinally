package hotelhub.lifecycle;

import hotelhub.model.BookingStatus;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class BookingStates {
    private final Map<BookingStatus, BookingState> states;

    public BookingStates(BookingState... registered) {
        Map<BookingStatus, BookingState> mapped = new EnumMap<>(BookingStatus.class);
        for (BookingState state : registered) {
            if (mapped.put(state.status(), state) != null) {
                throw new IllegalArgumentException("Duplicate booking state: " + state.status());
            }
        }
        if (mapped.size() != BookingStatus.values().length) {
            throw new IllegalArgumentException("Register every booking state.");
        }
        states = Map.copyOf(mapped);
    }

    public BookingState get(BookingStatus status) {
        return states.get(Objects.requireNonNull(status));
    }
}
