package hotelhub.inventory;
import hotelhub.error.RoomConfigurationException;
import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
public final class RoomFileLoader {
    private final Map<String, RoomCreator> creators;
    public RoomFileLoader(Map<String, RoomCreator> creators) {
        this.creators = Map.copyOf(creators);
    }
    public List<Room> load(Path file) {
        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (IOException e) {
            throw new RoomConfigurationException("Cannot read room inventory " + file + ": " + e.getMessage());
        }
        List<Room> rooms = new ArrayList<>();
        Set<Integer> numbers = new HashSet<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            try {
                Room room = parse(line);
                if (!numbers.add(room.number())) {
                    throw new IllegalArgumentException("Duplicate room number " + room.number() + ".");
                }
                rooms.add(room);
            } catch (IllegalArgumentException e) {
                throw new RoomConfigurationException(file + ", line " + (i + 1) + ": " + e.getMessage());
            }
        }
        if (rooms.isEmpty()) {
            throw new RoomConfigurationException("No rooms found in " + file + ".");
        }
        return List.copyOf(rooms);
    }
    private Room parse(String line) {
        String[] fields = line.split(";", -1);
        if (fields.length < 2 || fields.length > 3) {
            throw new IllegalArgumentException("Expected TYPE;NUMBER[;STATUS].");
        }
        String type = fields[0].strip().toUpperCase(Locale.ROOT);
        RoomCreator creator = creators.get(type);
        if (creator == null) {
            throw new IllegalArgumentException("Unknown room type: " + type);
        }
        int number = Integer.parseInt(fields[1].strip());
        RoomStatus status = fields.length == 2 ? RoomStatus.AVAILABLE
                : RoomStatus.valueOf(fields[2].strip().toUpperCase(Locale.ROOT));
        return creator.create(number, status);
    }
}