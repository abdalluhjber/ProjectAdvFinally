package hotelhub.model;

import hotelhub.error.InvalidBookingException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

public record DateRange(LocalDate checkIn, LocalDate checkOut) {
    public DateRange {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new InvalidBookingException("Checkout must be after check-in.");
        }
    }

    public long nights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
    }

    public long nightsIn(YearMonth month) {
        long monthStart = month.atDay(1).toEpochDay();
        long monthEnd = monthStart + month.lengthOfMonth();
        long start = Math.max(checkIn.toEpochDay(), monthStart);
        long end = Math.min(checkOut.toEpochDay(), monthEnd);
        return Math.max(0, end - start);
    }
}
