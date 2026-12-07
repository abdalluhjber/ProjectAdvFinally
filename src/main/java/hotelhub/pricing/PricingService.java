package hotelhub.pricing;
import hotelhub.model.DateRange;
import hotelhub.model.Extra;
import hotelhub.model.Guest;
import hotelhub.model.Money;
import hotelhub.model.Room;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.UnaryOperator;
public final class PricingService {
    private static final BigDecimal VAT_FACTOR = new BigDecimal("1.16");
    private final PriceCalculator baseCalculator;
    private final Map<Extra, UnaryOperator<PriceCalculator>> extraDecorators;
    private volatile PricingPolicy activePolicy;
    public PricingService(PriceCalculator baseCalculator, PricingPolicy activePolicy,
                          Map<Extra, UnaryOperator<PriceCalculator>> extraDecorators) {
        this.baseCalculator = Objects.requireNonNull(baseCalculator);
        this.activePolicy = Objects.requireNonNull(activePolicy);
        this.extraDecorators = Map.copyOf(extraDecorators);
    }
    public Money quote(Room room, DateRange dates, Guest guest, Set<Extra> extras) {
        PriceCalculator calculator = baseCalculator;
        for (Extra extra : extras) {
            UnaryOperator<PriceCalculator> decorator = extraDecorators.get(extra);
            if (decorator == null) {
                throw new IllegalArgumentException("No pricing rule configured for " + extra + ".");
            }
            calculator = decorator.apply(calculator);
        }
        BigDecimal subtotal = calculator.subtotal(room, dates.nights());
        BigDecimal adjusted = activePolicy.adjust(subtotal, dates, guest.membership());
        return Money.of(adjusted.multiply(VAT_FACTOR));
    }
    public void usePolicy(PricingPolicy policy) {
        activePolicy = Objects.requireNonNull(policy);
    }
}