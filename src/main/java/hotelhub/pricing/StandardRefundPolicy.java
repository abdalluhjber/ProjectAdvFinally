package hotelhub.pricing;
import hotelhub.model.Money;
import java.math.BigDecimal;
public final class StandardRefundPolicy implements RefundPolicy {
    private static final BigDecimal HALF = new BigDecimal("0.50");
    @Override
    public Money refund(Money total, long daysBeforeArrival) {
        if (daysBeforeArrival >= 7) {
            return total;
        }
        return Money.of(daysBeforeArrival >= 2 ? total.amount().multiply(HALF) : BigDecimal.ZERO);
    }
}