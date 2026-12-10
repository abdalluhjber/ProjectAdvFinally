package hotelhub.notification;

import java.time.Instant;
import java.util.Optional;

public record AuditEntry(Instant time, String action, Optional<Long> bookingId, String details) {
}