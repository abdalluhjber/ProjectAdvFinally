package hotelhub.pricing;
import hotelhub.model.DateRange;
import hotelhub.model.Membership;
import java.math.BigDecimal;
public final class RamadanPricingPolicy implements PricingPolicy {
    private static final BigDecimal OFFER = new BigDecimal("0.85");
    @Override
    public BigDecimal adjust(BigDecimal subtotal, DateRange dates, Membership membership) {
        return subtotal.multiply(OFFER);
    }
}