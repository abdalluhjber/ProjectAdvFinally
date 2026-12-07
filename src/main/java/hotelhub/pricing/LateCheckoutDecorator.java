package hotelhub.pricing;
import hotelhub.model.Room;
import java.math.BigDecimal;
public final class LateCheckoutDecorator extends ExtraPriceDecorator {
    private static final BigDecimal CHARGE = new BigDecimal("25");
    public LateCheckoutDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }
    @Override
    public BigDecimal subtotal(Room room, long nights) {
        return wrapped.subtotal(room, nights).add(CHARGE);
    }
}