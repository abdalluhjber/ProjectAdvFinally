package hotelhub.persistence;

import hotelhub.model.Room;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryRoomRepository implements RoomRepository {
    private final Map<Integer, Room> rooms = new LinkedHashMap<>();

    public InMemoryRoomRepository(List<Room> inventory) {
        for (Room room : inventory) {
            if (rooms.putIfAbsent(room.number(), room) != null) {
                throw new IllegalArgumentException("Duplicate room " + room.number() + ".");
            }
        }
    }

    @Override
    public Optional<Room> find(int number) {
        return Optional.ofNullable(rooms.get(number));
    }

    @Override
    public List<Room> findAll() {
        return List.copyOf(rooms.values());
    }
}