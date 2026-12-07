package hotelhub.inventory;
import hotelhub.model.SuiteRoom;
import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
public final class SuiteRoomCreator extends RoomCreator {
    @Override
    public Room create(int number, RoomStatus status) {
        return new SuiteRoom(number, status);
    }
}