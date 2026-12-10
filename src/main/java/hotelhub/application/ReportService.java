package hotelhub.application;

import hotelhub.model.Booking;
import hotelhub.model.Money;
import hotelhub.model.RefundRecord;
import hotelhub.persistence.BookingRepository;
import hotelhub.persistence.RoomRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public final class ReportService {
    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final ReportWriter writer;
    private final Object changesLock;

    public ReportService(BookingRepository bookings, RoomRepository rooms,
                         ReportWriter writer, Object changesLock) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.writer = writer;
        this.changesLock = changesLock;
    }

    public MonthlyReport generate(YearMonth month) {
        synchronized (changesLock) {
            List<Booking> reservations = bookings.findAll();
            long bookedNights = reservations.stream().filter(Booking::reservesDates)
                    .mapToLong(booking -> booking.dates().nightsIn(month)).sum();
            long capacity = (long) rooms.findAll().size() * month.lengthOfMonth();
            BigDecimal rate = capacity == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(bookedNights)
                    .divide(BigDecimal.valueOf(capacity), 12, RoundingMode.HALF_UP);

            // Part B assigns recognized revenue by arrival month and refunds by payment month.
            BigDecimal totals = reservations.stream().filter(Booking::recognizesRevenue)
                    .filter(booking -> YearMonth.from(booking.dates().checkIn()).equals(month))
                    .map(booking -> booking.total().amount()).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal refunds = reservations.stream().map(Booking::refund).flatMap(Optional::stream)
                    .filter(refund -> YearMonth.from(refund.paidOn()).equals(month))
                    .map(RefundRecord::amount).map(Money::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
            return new MonthlyReport(month, bookedNights, capacity, rate, Money.of(totals.subtract(refunds)));
        }
    }

    public MonthlyReport export(YearMonth month, Path path) {
        MonthlyReport report = generate(month);
        writer.write(report, path);
        return report;
    }
}