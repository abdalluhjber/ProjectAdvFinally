package hotelhub.model;

import hotelhub.error.InvalidBookingException;
import hotelhub.lifecycle.BookingState;
import hotelhub.lifecycle.TransitionContext;
import hotelhub.payment.PaymentReceipt;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class Booking {
    private final long id;
    private final Guest guest;
    private final Room room;
    private final DateRange dates;
    private final Set<Extra> extras;
    private final String specialRequests;
    private final Money total;
    private final BookingState state;
    private final Optional<PaymentReceipt> receipt;
    private final Optional<RefundRecord> refund;

    private Booking(Builder builder) {
        id = builder.id;
        guest = builder.guest;
        room = builder.room;
        dates = builder.dates;
        extras = Set.copyOf(builder.extras);
        specialRequests = builder.specialRequests;
        total = builder.total;
        state = builder.initialState;
        receipt = Optional.empty();
        refund = Optional.empty();
    }

    private Booking(Booking source, BookingState state, Optional<PaymentReceipt> receipt,
                    Optional<RefundRecord> refund) {
        id = source.id;
        guest = source.guest;
        room = source.room;
        dates = source.dates;
        extras = source.extras;
        specialRequests = source.specialRequests;
        total = source.total;
        this.state = Objects.requireNonNull(state);
        this.receipt = Objects.requireNonNull(receipt);
        this.refund = Objects.requireNonNull(refund);
    }

    public long id() { return id; }

    public Guest guest() { return guest; }

    public Room room() { return room; }

    public DateRange dates() { return dates; }

    public Set<Extra> extras() { return extras; }

    public String specialRequests() { return specialRequests; }

    public Money total() { return total; }

    public Optional<PaymentReceipt> receipt() { return receipt; }

    public Optional<RefundRecord> refund() { return refund; }

    public BookingStatus status() { return state.status(); }

    public boolean reservesDates() { return state.reservesDates(); }

    public boolean recognizesRevenue() { return state.recognizesRevenue(); }

    public Booking pay(TransitionContext context) {
        return advance(state.pay(context), context);
    }

    public Booking checkIn(TransitionContext context) {
        return advance(state.checkIn(context), context);
    }

    public Booking checkOut(TransitionContext context) {
        return advance(state.checkOut(context), context);
    }

    public Booking cancel(TransitionContext context) {
        return advance(state.cancel(context), context);
    }

    public Booking markNoShow(TransitionContext context) {
        return advance(state.markNoShow(context), context);
    }

    public Booking restored(BookingState recordedState, Optional<PaymentReceipt> recordedReceipt,
                            Optional<RefundRecord> recordedRefund) {
        return new Booking(this, recordedState, recordedReceipt, recordedRefund);
    }

    private Booking advance(BookingState next, TransitionContext context) {
        return new Booking(this, next, context.receipt(), context.paidRefund());
    }

    public static final class Builder {
        private final long id;
        private final BookingState initialState;
        private final Set<Extra> extras = EnumSet.noneOf(Extra.class);
        private Guest guest;
        private Room room;
        private DateRange dates;
        private Money total;
        private String specialRequests = "";

        public Builder(long id, BookingState initialState) {
            this.id = id;
            this.initialState = initialState;
        }

        public Builder guest(Guest guest) {
            this.guest = guest;
            return this;
        }

        public Builder room(Room room) {
            this.room = room;
            return this;
        }

        public Builder dates(DateRange dates) {
            this.dates = dates;
            return this;
        }

        public Builder addExtra(Extra extra) {
            if (extra == null) {
                throw new InvalidBookingException("Booking extra is required.");
            }
            extras.add(extra);
            return this;
        }

        public Builder specialRequests(String text) {
            specialRequests = text == null ? "" : text.strip();
            return this;
        }

        public Builder quote(Money total) {
            this.total = total;
            return this;
        }

        public Booking build() {
            if (id <= 0 || guest == null || room == null || dates == null || total == null) {
                throw new InvalidBookingException("Booking ID, guest, room, dates and price are required.");
            }
            if (initialState == null || initialState.status() != BookingStatus.PENDING) {
                throw new InvalidBookingException("A new booking must start PENDING.");
            }
            if (total.amount().signum() <= 0) {
                throw new InvalidBookingException("Booking price must be positive.");
            }
            return new Booking(this);
        }
    }
}
