package hotelhub.pricing;
import hotelhub.model.DateRange;
import hotelhub.model.Membership;
import java.math.BigDecimal;
public interface PricingPolicy {
    BigDecimal adjust(BigDecimal subtotal, DateRange dates, Membership membership);
}