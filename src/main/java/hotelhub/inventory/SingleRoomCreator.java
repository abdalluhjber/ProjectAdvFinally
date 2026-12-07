package hotelhub.inventory;
import hotelhub.model.SingleRoom;
import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
public final class SingleRoomCreator extends RoomCreator {
    @Override
    public Room create(int number, RoomStatus status) {
        return new SingleRoom(number, status);
    }
}