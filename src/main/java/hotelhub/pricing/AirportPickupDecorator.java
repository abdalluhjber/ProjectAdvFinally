package hotelhub.pricing;
import hotelhub.model.Room;
import java.math.BigDecimal;
public final class AirportPickupDecorator extends ExtraPriceDecorator {
    private static final BigDecimal CHARGE = new BigDecimal("20");
    public AirportPickupDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }
    @Override
    public BigDecimal subtotal(Room room, long nights) {
        return wrapped.subtotal(room, nights).add(CHARGE);
    }
}