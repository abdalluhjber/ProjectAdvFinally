package hotelhub.application;

import hotelhub.error.InvalidBookingException;
import hotelhub.error.RoomNotAvailableException;
import hotelhub.lifecycle.BookingStates;
import hotelhub.lifecycle.TransitionContext;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.Room;
import hotelhub.notification.BookingAction;
import hotelhub.notification.BookingEvent;
import hotelhub.notification.BookingEventPublisher;
import hotelhub.notification.EventOrigin;
import hotelhub.payment.PaymentService;
import hotelhub.persistence.BookingRepository;
import hotelhub.persistence.RoomRepository;
import hotelhub.pricing.PricingService;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.LongSupplier;

public final class BookingService {
    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final PricingService pricing;
    private final PaymentService payments;
    private final BookingStates states;
    private final BookingEventPublisher events;
    private final Clock clock;
    private final LongSupplier ids;
    private final Object changesLock;

    public BookingService(BookingRepository bookings, RoomRepository rooms, PricingService pricing,
                          PaymentService payments, BookingStates states, BookingEventPublisher events,
                          Clock clock, LongSupplier ids, Object changesLock) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.pricing = pricing;
        this.payments = payments;
        this.states = states;
        this.events = events;
        this.clock = clock;
        this.ids = ids;
        this.changesLock = changesLock;
    }

    public long nextBookingId() {
        return ids.getAsLong();
    }

    public Booking create(long id, BookingRequest request) {
        synchronized (changesLock) {
            if (bookings.find(id).isPresent()) {
                throw new InvalidBookingException("Booking #" + id + " already exists.");
            }
            Room room = rooms.find(request.roomNumber()).orElseThrow(
                    () -> new RoomNotAvailableException("Room " + request.roomNumber() + " does not exist."));
            if (!room.isBookable()) {
                throw new RoomNotAvailableException("Room " + room.number() + " is under maintenance.");
            }
            if (bookings.hasConflict(room.number(), request.dates(), id)) {
                throw new RoomNotAvailableException("Room " + room.number() + " is booked for overlapping dates.");
            }
            Booking.Builder builder = new Booking.Builder(id, states.get(BookingStatus.PENDING))
                    .guest(request.guest()).room(room).dates(request.dates())
                    .specialRequests(request.specialRequests())
                    .quote(pricing.quote(room, request.dates(), request.guest(), request.extras()));
            request.extras().forEach(builder::addExtra);
            Booking booking = builder.build();
            bookings.save(booking);
            publish(booking, BookingAction.CREATE, Optional.empty(), clock.instant());
            return booking;
        }
    }

    public Booking booking(long id) {
        synchronized (changesLock) {
            return bookings.find(id).orElseThrow(() -> new InvalidBookingException("Booking #" + id + " not found."));
        }
    }

    public List<Booking> bookings() {
        synchronized (changesLock) {
            return bookings.findAll();
        }
    }

    public List<Room> rooms() {
        synchronized (changesLock) {
            return rooms.findAll();
        }
    }

    public void pay(long id) {
        transition(id, BookingAction.PAY, Booking::pay);
    }

    public void checkIn(long id) {
        transition(id, BookingAction.CHECK_IN, Booking::checkIn);
    }

    public void checkOut(long id) {
        transition(id, BookingAction.CHECK_OUT, Booking::checkOut);
    }

    public void cancel(long id) {
        transition(id, BookingAction.CANCEL, Booking::cancel);
    }

    public void markNoShow(long id) {
        transition(id, BookingAction.MARK_NO_SHOW, Booking::markNoShow);
    }

    private void transition(long id, BookingAction action, BiFunction<Booking, TransitionContext, Booking> apply) {
        synchronized (changesLock) {
            Booking before = booking(id);
            Instant now = clock.instant();
            TransitionContext context = new BookingOperationContext(
                    before, states, payments, LocalDate.ofInstant(now, clock.getZone()));
            Booking after = apply.apply(before, context);
            bookings.save(after);
            publish(after, action, Optional.of(before.status()), now);
        }
    }

    private void publish(Booking booking, BookingAction action, Optional<BookingStatus> from, Instant now) {
        events.publish(new BookingEvent(booking.id(), booking.guest(), booking.room().number(), action,
                EventOrigin.FORWARD, from, Optional.of(booking.status()), now));
    }
}
