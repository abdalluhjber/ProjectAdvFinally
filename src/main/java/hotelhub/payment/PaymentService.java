package hotelhub.payment;
import hotelhub.error.PaymentException;
import hotelhub.model.Booking;
import hotelhub.model.Money;
import hotelhub.model.RefundRecord;
import hotelhub.pricing.RefundPolicySelector;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
public final class PaymentService {
    private final PaymentProviders providers;
    private final RefundPolicySelector refundPolicies;
    public PaymentService(PaymentProviders providers, RefundPolicySelector refundPolicies) {
        this.providers = providers;
        this.refundPolicies = refundPolicies;
    }
    public PaymentReceipt charge(long bookingId, Money total) {
        return providers.active().charge(bookingId, total);
    }
    public Optional<RefundRecord> refund(Booking booking, LocalDate today) {
        PaymentReceipt receipt = booking.receipt().orElseThrow(
                () -> new PaymentException("Booking " + booking.id() + " has no successful payment."));
        long daysToArrival = ChronoUnit.DAYS.between(today, booking.dates().checkIn());
        Money amount = refundPolicies.forMembership(booking.guest().membership())
                .refund(booking.total(), daysToArrival);
        if (amount.amount().signum() == 0) {
            return Optional.empty();
        }
        providers.forReceipt(receipt).refund(receipt, amount);
        return Optional.of(new RefundRecord(amount, today));
    }
}
        