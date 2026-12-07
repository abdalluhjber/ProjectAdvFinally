package hotelhub.pricing;
import hotelhub.model.Room;
import java.math.BigDecimal;
public interface PriceCalculator {
    BigDecimal subtotal(Room room, long nights);
}