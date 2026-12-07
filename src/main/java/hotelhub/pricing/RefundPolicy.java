package hotelhub.pricing;
import hotelhub.model.Money;
public interface RefundPolicy {
    Money refund(Money total, long daysBeforeArrival);
}