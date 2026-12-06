package hotelhub.lifecycle;

import hotelhub.model.BookingStatus;

public final class CheckedOutState implements BookingState {
    @Override
    public BookingStatus status() {
        return BookingStatus.CHECKED_OUT;
    }

    @Override
    public boolean reservesDates() {
        return true;
    }

    @Override
    public boolean recognizesRevenue() {
        return true;
    }
}
