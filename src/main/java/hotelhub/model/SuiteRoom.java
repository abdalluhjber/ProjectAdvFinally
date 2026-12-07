package hotelhub.model;
import java.math.BigDecimal;
public final class SuiteRoom extends Room {
    private static final BigDecimal ROOM_PER_NIGHT = new BigDecimal("150");
    private static final BigDecimal BUTLER_PER_NIGHT = new BigDecimal("30");
    private static final BigDecimal WELCOME_BASKET = new BigDecimal("25");
    public SuiteRoom(int number, RoomStatus status) {
        super(number, "SUITE", status);
    }
    @Override
    public BigDecimal baseCharge(long nights) {
        return ROOM_PER_NIGHT.add(BUTLER_PER_NIGHT).multiply(BigDecimal.valueOf(nights)).add(WELCOME_BASKET);
    }
}