package hotelhub.model;
import java.math.BigDecimal;
public final class DoubleRoom extends Room {
    private static final BigDecimal ROOM_PER_NIGHT = new BigDecimal("80");
    private static final BigDecimal BREAKFAST_PER_NIGHT = new BigDecimal("10");
    public DoubleRoom(int number, RoomStatus status) {
        super(number, "DOUBLE", status);
    }
    @Override
    public BigDecimal baseCharge(long nights) {
        return ROOM_PER_NIGHT.add(BREAKFAST_PER_NIGHT).multiply(BigDecimal.valueOf(nights));
    }
}