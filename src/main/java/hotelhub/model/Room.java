package hotelhub.model;
import hotelhub.error.RoomNotAvailableException;
import hotelhub.error.UndoUnavailableException;
import java.math.BigDecimal;
import java.util.Objects;
public abstract class Room {
    private final int number;
    private final String type;
    private RoomStatus status;
    protected Room(int number, String type, RoomStatus status) {
        if (number <= 0) {
            throw new IllegalArgumentException("Room number must be positive.");
        }
        this.number = number;
        this.type = Objects.requireNonNull(type);
        this.status = Objects.requireNonNull(status);
    }
    public final int number() {
        return number;
    }
    public final String type() {
        return type;
    }
    public final RoomStatus status() {
        return status;
    }
    public abstract BigDecimal baseCharge(long nights);
    public final boolean isBookable() {
        return status != RoomStatus.MAINTENANCE;
    }
    public final void occupy() {
        changeStatus(RoomStatus.AVAILABLE, RoomStatus.OCCUPIED);
    }
    public final void markDirty() {
        changeStatus(RoomStatus.OCCUPIED, RoomStatus.DIRTY);
    }
    public final void clean() {
        changeStatus(RoomStatus.DIRTY, RoomStatus.AVAILABLE);
    }
    public final void restoreStatus(RoomStatus expected, RoomStatus target) {
        if (status != expected) {
            throw new UndoUnavailableException("Room " + number + " changed since the recorded action.");
        }
        status = Objects.requireNonNull(target);
    }
    private void changeStatus(RoomStatus expected, RoomStatus target) {
        if (status != expected) {
        	  throw new RoomNotAvailableException("Room " + number + " is " + status
                      + ". Expected " + expected + ".");
          }
          status = target;
      }
  }
        