package hotelhub.persistence;

import hotelhub.model.HousekeepingTask;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, HousekeepingTask> tasks = new LinkedHashMap<>();

    @Override
    public Optional<HousekeepingTask> findForBooking(long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<HousekeepingTask> findAll() {
        return List.copyOf(tasks.values());
    }

    @Override
    public void save(HousekeepingTask task) {
        tasks.put(task.bookingId(), task);
    }

    @Override
    public void removeForBooking(long id) {
        tasks.remove(id);
    }
}