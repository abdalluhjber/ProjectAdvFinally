package hotelhub.persistence;

import hotelhub.model.Room;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    Optional<Room> find(int number);

    List<Room> findAll();
}