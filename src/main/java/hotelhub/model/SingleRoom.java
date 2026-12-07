package hotelhub.model;
import java.math.BigDecimal;
public final class SingleRoom extends Room {
    private static final BigDecimal ROOM_PER_NIGHT = new BigDecimal("50");
    public SingleRoom(int number, RoomStatus status) {
        super(number, "SINGLE", status);
    }
    @Override
    public BigDecimal baseCharge(long nights) {
        return ROOM_PER_NIGHT.multiply(BigDecimal.valueOf(nights));
    }
}