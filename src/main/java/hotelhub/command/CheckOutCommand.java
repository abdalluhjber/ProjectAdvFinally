package hotelhub.command;

import hotelhub.application.BookingService;
import hotelhub.notification.BookingAction;

public final class CheckOutCommand extends BookingCommand {
    public CheckOutCommand(BookingService bookings, UndoStore undoStore, long id) {
        super(bookings, undoStore, id, bookings.booking(id).room().number(), BookingAction.CHECK_OUT);
    }

    @Override
    protected void perform() {
        bookings.checkOut(bookingId());
    }
}