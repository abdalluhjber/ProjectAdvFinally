package hotelhub.lifecycle;

import hotelhub.error.InvalidStateTransitionException;
import hotelhub.model.BookingStatus;

public interface BookingState {
    BookingStatus status();

    default boolean reservesDates() {
        return false;
    }

    default boolean recognizesRevenue() {
        return false;
    }

    default BookingState pay(TransitionContext context) {
        throw rejected("pay");
    }

    default BookingState checkIn(TransitionContext context) {
        throw rejected("check in");
    }

    default BookingState checkOut(TransitionContext context) {
        throw rejected("check out");
    }

    default BookingState cancel(TransitionContext context) {
        throw rejected("cancel");
    }

    default BookingState markNoShow(TransitionContext context) {
        throw rejected("mark no-show for");
    }

    private InvalidStateTransitionException rejected(String action) {
        return new InvalidStateTransitionException("Cannot " + action + " a " + status() + " booking.");
    }
}
