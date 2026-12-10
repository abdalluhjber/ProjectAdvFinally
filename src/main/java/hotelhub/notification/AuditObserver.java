package hotelhub.notification;

import java.util.Optional;

public final class AuditObserver implements BookingObserver {
    private final AuditLog audit;

    public AuditObserver(AuditLog audit) {
        this.audit = audit;
    }

    @Override
    public void onBookingEvent(BookingEvent event) {
        audit.append(new AuditEntry(event.occurredAt(), "BOOKING_" + event.action(),
                Optional.of(event.bookingId()), event.describe()));
    }
}