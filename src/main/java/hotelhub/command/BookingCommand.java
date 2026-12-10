package hotelhub.command;

import hotelhub.application.BookingService;
import hotelhub.error.UndoUnavailableException;
import hotelhub.notification.BookingAction;
import hotelhub.notification.EventOrigin;

public abstract class BookingCommand implements Command {
    protected final BookingService bookings;
    private final UndoStore undoStore;
    private final long bookingId;
    private final int roomNumber;
    private final BookingAction action;
    private ReservationSnapshot before;
    private ReservationSnapshot after;

    protected BookingCommand(BookingService bookings, UndoStore undoStore, long bookingId,
                             int roomNumber, BookingAction action) {
        this.bookings = bookings;
        this.undoStore = undoStore;
        this.bookingId = bookingId;
        this.roomNumber = roomNumber;
        this.action = action;
    }

    @Override
    public final String label() {
        return getClass().getSimpleName();
    }

    @Override
    public final long bookingId() {
        return bookingId;
    }

    @Override
    public final void execute() {
        if (after != null) {
            throw new UndoUnavailableException("Use redo to repeat a recorded command.");
        }
        ReservationSnapshot original = undoStore.capture(bookingId, roomNumber);
        perform();
        after = undoStore.capture(bookingId, roomNumber);
        before = original;
    }

    @Override
    public final void undo() {
        requireExecuted();
        undoStore.restore(after, before, action, EventOrigin.UNDO);
    }

    @Override
    public final void redo() {
        requireExecuted();
        undoStore.restore(before, after, action, EventOrigin.REDO);
    }

    protected abstract void perform();

    private void requireExecuted() {
        if (after == null) {
            throw new UndoUnavailableException("The command has not executed successfully.");
        }
    }
}