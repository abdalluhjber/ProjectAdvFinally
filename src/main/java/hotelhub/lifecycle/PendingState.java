package hotelhub.lifecycle;

import hotelhub.model.BookingStatus;

public final class PendingState implements BookingState {
    @Override
    public BookingStatus status() {
        return BookingStatus.PENDING;
    }

    @Override
    public boolean reservesDates() {
        return true;
    }

    @Override
    public BookingState pay(TransitionContext context) {
        BookingState next = context.state(BookingStatus.CONFIRMED);
        context.charge();
        return next;
    }

    @Override
    public BookingState cancel(TransitionContext context) {
        return context.state(BookingStatus.CANCELLED);
    }
}
