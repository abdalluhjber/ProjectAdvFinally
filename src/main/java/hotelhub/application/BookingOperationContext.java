package hotelhub.application;

import hotelhub.error.InvalidStateTransitionException;
import hotelhub.lifecycle.BookingState;
import hotelhub.lifecycle.BookingStates;
import hotelhub.lifecycle.TransitionContext;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.RefundRecord;
import hotelhub.payment.PaymentReceipt;
import hotelhub.payment.PaymentService;

import java.time.LocalDate;
import java.util.Optional;

final class BookingOperationContext implements TransitionContext {
    private final Booking booking;
    private final BookingStates states;
    private final PaymentService payments;
    private final LocalDate today;
    private Optional<PaymentReceipt> receipt;
    private Optional<RefundRecord> paidRefund;

    BookingOperationContext(Booking booking, BookingStates states, PaymentService payments,
                            LocalDate today) {
        this.booking = booking;
        this.states = states;
        this.payments = payments;
        this.today = today;
        receipt = booking.receipt();
        paidRefund = booking.refund();
    }

    @Override
    public BookingState state(BookingStatus status) {
        return states.get(status);
    }

    @Override
    public void charge() {
        receipt = Optional.of(payments.charge(booking.id(), booking.total()));
    }

    @Override
    public void refund() {
        paidRefund = payments.refund(booking, today);
    }

    @Override
    public void requireArrivalToday() {
        if (!today.equals(booking.dates().checkIn())) {
            throw new InvalidStateTransitionException("Check-in is only allowed on "
                    + booking.dates().checkIn() + ".");
        }
    }

    @Override
    public void requireNoShowDate() {
        if (today.isBefore(booking.dates().checkIn())) {
            throw new InvalidStateTransitionException("No-show is only allowed on or after "
                    + booking.dates().checkIn() + ".");
        }
    }

    @Override
    public void occupyRoom() {
        booking.room().occupy();
    }

    @Override
    public void dirtyRoom() {
        booking.room().markDirty();
    }

    @Override
    public Optional<PaymentReceipt> receipt() { return receipt; }

    @Override
    public Optional<RefundRecord> paidRefund() { return paidRefund; }
}
