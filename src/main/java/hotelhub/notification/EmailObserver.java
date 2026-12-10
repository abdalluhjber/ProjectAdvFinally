package hotelhub.notification;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class EmailObserver implements BookingObserver {
    private final Consumer<String> output;
    private final List<BookingEvent> delivered = new ArrayList<>();

    public EmailObserver(Consumer<String> output) {
        this.output = output;
    }

    @Override
    public synchronized void onBookingEvent(BookingEvent event) {
        output.accept("[EMAIL] " + event.guest().email().value() + " | " + event.describe());
        delivered.add(event);
    }

    public synchronized List<BookingEvent> delivered() {
        return List.copyOf(delivered);
    }
}