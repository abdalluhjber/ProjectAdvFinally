package hotelhub.pricing;
import hotelhub.model.DateRange;
import hotelhub.model.Membership;
import java.math.BigDecimal;
import java.time.Month;
import java.util.Map;
public final class StandardPricingPolicy implements PricingPolicy {
    private static final BigDecimal SUMMER = new BigDecimal("1.20");
    private static final BigDecimal LONG_STAY = new BigDecimal("0.90");
    private static final Map<Membership, BigDecimal> MEMBER_FACTORS = Map.of(
            Membership.SILVER, new BigDecimal("0.95"),
            Membership.GOLD, new BigDecimal("0.90"));
    @Override
    public BigDecimal adjust(BigDecimal subtotal, DateRange dates, Membership membership) {
        Month month = dates.checkIn().getMonth();
        BigDecimal afterSeason = month == Month.JULY || month == Month.AUGUST
                ? subtotal.multiply(SUMMER) : subtotal;
        BigDecimal afterStay = dates.nights() >= 7 ? afterSeason.multiply(LONG_STAY) : afterSeason;
        return afterStay.multiply(MEMBER_FACTORS.getOrDefault(membership, BigDecimal.ONE));
    }
}