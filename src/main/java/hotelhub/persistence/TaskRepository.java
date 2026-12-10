package hotelhub.persistence;

import hotelhub.model.HousekeepingTask;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    Optional<HousekeepingTask> findForBooking(long id);

    List<HousekeepingTask> findAll();

    void save(HousekeepingTask task);

    void removeForBooking(long id);
}