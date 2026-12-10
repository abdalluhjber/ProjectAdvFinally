package hotelhub.command;

import hotelhub.error.RoomNotAvailableException;
import hotelhub.error.UndoUnavailableException;
import hotelhub.lifecycle.BookingStates;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.Room;
import hotelhub.notification.BookingAction;
import hotelhub.notification.BookingEvent;
import hotelhub.notification.BookingEventPublisher;
import hotelhub.notification.EventOrigin;
import hotelhub.persistence.BookingRepository;
import hotelhub.persistence.RoomRepository;
import hotelhub.persistence.TaskRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

public final class UndoStore {
    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final TaskRepository tasks;
    private final BookingStates states;
    private final BookingEventPublisher events;
    private final Clock clock;
    private final Object changesLock;

    public UndoStore(BookingRepository bookings, RoomRepository rooms, TaskRepository tasks,
                     BookingStates states, BookingEventPublisher events, Clock clock, Object changesLock) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.tasks = tasks;
        this.states = states;
        this.events = events;
        this.clock = clock;
        this.changesLock = changesLock;
    }

    public ReservationSnapshot capture(long bookingId, int roomNumber) {
        synchronized (changesLock) {
            return new ReservationSnapshot(bookingId, roomNumber, bookings.find(bookingId).map(BookingSnapshot::capture),
                    room(roomNumber).status(), tasks.findForBooking(bookingId));
        }
    }

    public void restore(ReservationSnapshot expected, ReservationSnapshot target, BookingAction action,
                        EventOrigin origin) {
        synchronized (changesLock) {
            if (expected.bookingId() != target.bookingId() || expected.roomNumber() != target.roomNumber()) {
                throw new UndoUnavailableException("History entries refer to different reservations.");
            }
            if (origin == EventOrigin.UNDO && expected.booking().flatMap(BookingSnapshot::refund).isPresent()) {
                throw new UndoUnavailableException("Cannot undo a cancellation whose refund has already been paid.");
            }
            if (!capture(expected.bookingId(), expected.roomNumber()).equals(expected)) {
                throw new UndoUnavailableException("Booking, room, or housekeeping task changed since the recorded action.");
            }

            Room room = room(target.roomNumber());
            Optional<Booking> restored = target.booking().map(snapshot -> snapshot.restore(room, states));
            restored.ifPresent(booking -> validateRestore(booking, action, origin));
            BookingSnapshot details = target.booking().or(() -> expected.booking())
                    .orElseThrow(() -> new UndoUnavailableException("The reservation has no booking to restore."));

            room.restoreStatus(expected.roomStatus(), target.roomStatus());
            restored.ifPresentOrElse(bookings::save, () -> bookings.remove(target.bookingId()));
            target.task().ifPresentOrElse(tasks::save, () -> tasks.removeForBooking(target.bookingId()));

            Optional<BookingStatus> from = expected.booking().map(BookingSnapshot::status);
            Optional<BookingStatus> to = target.booking().map(BookingSnapshot::status);
            events.publish(new BookingEvent(target.bookingId(), details.guest(), room.number(), action,
                    origin, from, to, clock.instant()));
        }
    }

    private void validateRestore(Booking booking, BookingAction action, EventOrigin origin) {
        if (booking.reservesDates() && (!booking.room().isBookable()
                || bookings.hasConflict(booking.room().number(), booking.dates(), booking.id()))) {
            throw new UndoUnavailableException("Cannot restore booking #" + booking.id()
                    + ". Room " + booking.room().number() + " is unavailable for those dates.");
        }
        if (origin == EventOrigin.REDO && action == BookingAction.CHECK_IN
                && !LocalDate.now(clock).equals(booking.dates().checkIn())) {
            throw new UndoUnavailableException("Check-in can only be redone on " + booking.dates().checkIn() + ".");
        }
    }

    private Room room(int number) {
        return rooms.find(number).orElseThrow(() -> new RoomNotAvailableException("Room " + number + " not found."));
    }
}