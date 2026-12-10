package hotelhub.command;

import hotelhub.model.HousekeepingTask;
import hotelhub.model.RoomStatus;

import java.util.Optional;

public record ReservationSnapshot(long bookingId, int roomNumber, Optional<BookingSnapshot> booking,
                                  RoomStatus roomStatus, Optional<HousekeepingTask> task) {
}