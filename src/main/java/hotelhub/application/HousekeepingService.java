package hotelhub.application;

import hotelhub.error.InvalidBookingException;
import hotelhub.error.InvalidStateTransitionException;
import hotelhub.model.HousekeepingTask;
import hotelhub.model.Room;
import hotelhub.persistence.RoomRepository;
import hotelhub.persistence.TaskRepository;

import java.util.List;

public final class HousekeepingService {
    private final RoomRepository rooms;
    private final TaskRepository tasks;
    private final Object changesLock;

    public HousekeepingService(RoomRepository rooms, TaskRepository tasks, Object changesLock) {
        this.rooms = rooms;
        this.tasks = tasks;
        this.changesLock = changesLock;
    }

    public List<HousekeepingTask> tasks() {
        synchronized (changesLock) {
            return tasks.findAll();
        }
    }

    public void clean(long bookingId) {
        synchronized (changesLock) {
            HousekeepingTask task = tasks.findForBooking(bookingId).orElseThrow(
                    () -> new InvalidBookingException("No housekeeping task for booking #" + bookingId + "."));
            if (task.completed()) {
                throw new InvalidStateTransitionException("The housekeeping task is already completed.");
            }
            Room room = rooms.find(task.roomNumber()).orElseThrow(
                    () -> new InvalidBookingException("Room " + task.roomNumber() + " not found."));
            room.clean();
            tasks.save(task.complete());
        }
    }
}