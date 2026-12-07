package hotelhub.pricing;
import java.util.Objects;
public abstract class ExtraPriceDecorator implements PriceCalculator {
    protected final PriceCalculator wrapped;
    protected ExtraPriceDecorator(PriceCalculator wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped);
    }
}