package hotelhub.command;

import hotelhub.application.BookingRequest;
import hotelhub.application.BookingService;
import hotelhub.notification.BookingAction;

public final class CreateBookingCommand extends BookingCommand {
    private final BookingRequest request;

    public CreateBookingCommand(BookingService bookings, UndoStore undoStore, BookingRequest request) {
        super(bookings, undoStore, bookings.nextBookingId(), request.roomNumber(), BookingAction.CREATE);
        this.request = request;
    }

    @Override
    protected void perform() {
        bookings.create(bookingId(), request);
    }
}