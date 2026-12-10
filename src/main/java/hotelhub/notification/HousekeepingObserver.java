package hotelhub.notification;

import hotelhub.model.HousekeepingTask;
import hotelhub.persistence.TaskRepository;

public final class HousekeepingObserver implements BookingObserver {
    private final TaskRepository tasks;

    public HousekeepingObserver(TaskRepository tasks) {
        this.tasks = tasks;
    }

    @Override
    public void onBookingEvent(BookingEvent event) {
        if (event.action() == BookingAction.CHECK_OUT && event.origin() == EventOrigin.FORWARD) {
            tasks.save(new HousekeepingTask(event.bookingId(), event.roomNumber(), false));
        }
    }
}