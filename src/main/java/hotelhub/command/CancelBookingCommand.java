package hotelhub.command;

import hotelhub.application.BookingService;
import hotelhub.notification.BookingAction;

public final class CancelBookingCommand extends BookingCommand {
    public CancelBookingCommand(BookingService bookings, UndoStore undoStore, long id) {
        super(bookings, undoStore, id, bookings.booking(id).room().number(), BookingAction.CANCEL);
    }

    @Override
    protected void perform() {
        bookings.cancel(bookingId());
    }
}