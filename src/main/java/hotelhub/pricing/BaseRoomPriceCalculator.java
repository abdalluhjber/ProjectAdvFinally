package hotelhub.pricing;
import hotelhub.model.Room;
import java.math.BigDecimal;
public final class BaseRoomPriceCalculator implements PriceCalculator {
    @Override
    public BigDecimal subtotal(Room room, long nights) {
        return room.baseCharge(nights);
    }
}