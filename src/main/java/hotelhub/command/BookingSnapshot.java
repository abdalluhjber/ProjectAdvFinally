package hotelhub.command;

import hotelhub.lifecycle.BookingStates;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.DateRange;
import hotelhub.model.Extra;
import hotelhub.model.Guest;
import hotelhub.model.Money;
import hotelhub.model.RefundRecord;
import hotelhub.model.Room;
import hotelhub.payment.PaymentReceipt;

import java.util.Optional;
import java.util.Set;

public record BookingSnapshot(long id, Guest guest, int roomNumber, DateRange dates, Set<Extra> extras,
                              String specialRequests, Money total, BookingStatus status,
                              Optional<PaymentReceipt> receipt, Optional<RefundRecord> refund) {
    public BookingSnapshot {
        extras = Set.copyOf(extras);
    }

    public static BookingSnapshot capture(Booking booking) {
        return new BookingSnapshot(booking.id(), booking.guest(), booking.room().number(),
                booking.dates(), booking.extras(), booking.specialRequests(), booking.total(),
                booking.status(), booking.receipt(), booking.refund());
    }

    public Booking restore(Room room, BookingStates states) {
        Booking.Builder builder = new Booking.Builder(id, states.get(BookingStatus.PENDING))
                .guest(guest).room(room).dates(dates).specialRequests(specialRequests).quote(total);
        extras.forEach(builder::addExtra);
        return builder.build().restored(states.get(status), receipt, refund);
    }
}