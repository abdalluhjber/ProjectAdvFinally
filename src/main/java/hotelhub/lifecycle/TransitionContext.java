package hotelhub.lifecycle;

import hotelhub.model.BookingStatus;
import hotelhub.model.RefundRecord;
import hotelhub.payment.PaymentReceipt;

import java.util.Optional;

public interface TransitionContext {
    BookingState state(BookingStatus status);

    void charge();

    void refund();

    void requireArrivalToday();

    void requireNoShowDate();

    void occupyRoom();

    void dirtyRoom();

    Optional<PaymentReceipt> receipt();

    Optional<RefundRecord> paidRefund();
}
