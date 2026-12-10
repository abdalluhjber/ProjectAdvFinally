package hotelhub.command;

import hotelhub.application.BookingService;
import hotelhub.notification.BookingAction;

public final class CheckInCommand extends BookingCommand {
    public CheckInCommand(BookingService bookings, UndoStore undoStore, long id) {
        super(bookings, undoStore, id, bookings.booking(id).room().number(), BookingAction.CHECK_IN);
    }

    @Override
    protected void perform() {
        bookings.checkIn(bookingId());
    }
}