package hotelhub.notification;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class SmsObserver implements BookingObserver {
    private final Consumer<String> output;
    private final List<BookingEvent> delivered = new ArrayList<>();

    public SmsObserver(Consumer<String> output) {
        this.output = output;
    }

    @Override
    public synchronized void onBookingEvent(BookingEvent event) {
        event.guest().phone().ifPresent(number -> {
            output.accept("[SMS] " + number + " | " + event.describe());
            delivered.add(event);
        });
    }

    public synchronized List<BookingEvent> delivered() {
        return List.copyOf(delivered);
    }
}