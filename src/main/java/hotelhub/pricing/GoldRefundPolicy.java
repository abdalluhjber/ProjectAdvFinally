package hotelhub.pricing;
import hotelhub.model.Money;
public final class GoldRefundPolicy implements RefundPolicy {
    @Override
    public Money refund(Money total, long daysBeforeArrival) {
        return total;
    }
}