package hotelhub.notification;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class BookingEventPublisher {
    private final List<BookingObserver> observers = new CopyOnWriteArrayList<>();
    private final Consumer<String> deliveryErrors;

    public BookingEventPublisher(Consumer<String> deliveryErrors) {
        this.deliveryErrors = Objects.requireNonNull(deliveryErrors);
    }

    public void register(BookingObserver observer) {
        observers.add(Objects.requireNonNull(observer));
    }

    public void publish(BookingEvent event) {
        for (BookingObserver observer : observers) {
            try {
                observer.onBookingEvent(event);
            } catch (RuntimeException e) {
                deliveryErrors.accept("Booking #" + event.bookingId() + " "
                        + observer.getClass().getSimpleName() + " failed: " + e.getMessage());
            }
        }
    }
}