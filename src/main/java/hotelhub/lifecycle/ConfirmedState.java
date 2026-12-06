package hotelhub.lifecycle;

import hotelhub.model.BookingStatus;

public final class ConfirmedState implements BookingState {
    @Override
    public BookingStatus status() {
        return BookingStatus.CONFIRMED;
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
    public BookingState checkIn(TransitionContext context) {
        BookingState next = context.state(BookingStatus.CHECKED_IN);
        context.requireArrivalToday();
        context.occupyRoom();
        return next;
    }

    @Override
    public BookingState cancel(TransitionContext context) {
        BookingState next = context.state(BookingStatus.CANCELLED);
        context.refund();
        return next;
    }

    @Override
    public BookingState markNoShow(TransitionContext context) {
        BookingState next = context.state(BookingStatus.NO_SHOW);
        context.requireNoShowDate();
        return next;
    }
}
