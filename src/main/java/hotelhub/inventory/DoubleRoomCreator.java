package hotelhub.inventory;
import hotelhub.model.DoubleRoom;
import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
public final class DoubleRoomCreator extends RoomCreator {
    @Override
    public Room create(int number, RoomStatus status) {
        return new DoubleRoom(number, status);
    }
}