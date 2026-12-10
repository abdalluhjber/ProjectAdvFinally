package hotelhub.model;

public record HousekeepingTask(long bookingId, int roomNumber, boolean completed) {
    public HousekeepingTask complete() {
        return new HousekeepingTask(bookingId, roomNumber, true);
    }
}