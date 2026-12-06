package hotelhub.lifecycle;

import hotelhub.model.BookingStatus;

public final class CheckedInState implements BookingState {
    @Override
    public BookingStatus status() {
        return BookingStatus.CHECKED_IN;
    }

    @Override
    public boolean reservesDates() {
        return true;
    }

    @Override
    public boolean recognizesRevenue() {
        return true;
    }

    @Override
    public BookingState checkOut(TransitionContext context) {
        BookingState next = context.state(BookingStatus.CHECKED_OUT);
        context.dirtyRoom();
        return next;
    }
}
