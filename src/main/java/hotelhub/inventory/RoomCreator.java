package hotelhub.inventory;
import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
public abstract class RoomCreator {
    public abstract Room create(int number, RoomStatus status);
}