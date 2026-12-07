package hotelhub.ui;
import hotelhub.application.BookingRequest;
import hotelhub.command.CancelBookingCommand;
import hotelhub.command.CheckInCommand;
import hotelhub.command.CheckOutCommand;
import hotelhub.command.CreateBookingCommand;
import hotelhub.error.InvalidEmailException;
import hotelhub.error.InvalidStateTransitionException;
import hotelhub.error.PaymentException;
import hotelhub.error.RoomNotAvailableException;
import hotelhub.error.UndoUnavailableException;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.DateRange;
import hotelhub.model.Email;
import hotelhub.model.Extra;
import hotelhub.model.Guest;
import hotelhub.model.HousekeepingTask;
import hotelhub.model.Membership;
import hotelhub.notification.AuditEntry;
import hotelhub.notification.BookingAction;
import hotelhub.payment.GlobalPayAdapter;
import hotelhub.payment.PayFastAdapter;
import java.io.PrintStream;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
public final class AcceptanceScenarios {
    private static final int YEAR = 2026;
    private static final Set<Extra> SUITE_EXTRAS = Set.of(Extra.AIRPORT_PICKUP, Extra.LATE_CHECKOUT);
    private static final BookingAction[] CHECKOUT_FLOW = {
            BookingAction.CREATE, BookingAction.PAY, BookingAction.CHECK_IN, BookingAction.CHECK_OUT
    };
    private final Function<Clock, HotelSession> sessions;
    public AcceptanceScenarios(Function<Clock, HotelSession> sessions) {
        this.sessions = sessions;
    }
    public List<ScenarioResult> runAll() {
        List<ScenarioResult> results = new ArrayList<>();
        pricing(results);
        payments(results);
        cancellations(results);
        roomsAndLifecycle(results);
        history(results);
        return List.copyOf(results);
    }
    public boolean printResults(PrintStream output) {
        List<ScenarioResult> results = runAll();
        output.println("=== Appendix A acceptance scenarios ===");
        for (ScenarioResult result : results) {
            output.printf("%-3s | Expected: %s | Actual: %s | %s%n",
                    result.id(), result.expected(), result.actual(), result.passed() ? "PASS" : "FAIL");
        }
        long passed = results.stream().filter(ScenarioResult::passed).count();
        output.printf("%d/%d scenarios passed.%n", passed, results.size());
        return passed == results.size();
    }
    private void pricing(List<ScenarioResult> results) {
        check(results, "P1", "174.00", () -> p1(march(1)).total().toString());
        check(results, "P2", "231.42", () -> p2(march(1)).total().toString());
        check(results, "P3", "1702.56", () -> p3(march(1)).total().toString());
        check(results, "P4", "266.22", () -> {
            HotelSession session = fresh(date(2, 1));
            session.selectPricing("ramadan");
            return create(session, 201, date(2, 15), date(2, 18), Membership.REGULAR, Set.of(), true)
                    .total().toString();
        });
        check(results, "P5", "231.42", () -> {
            HotelSession session = march(1);
            long id = p2(session).id();
            session.selectPricing("ramadan");
            return session.bookings().booking(id).total().toString();
        });
    }
    private void payments(List<ScenarioResult> results) {
        check(results, "Y1", "CONFIRMED via payfast", () -> {
            HotelSession session = march(1);
            long id = p1(session).id();
            session.providers().select(PayFastAdapter.ID);
            session.bookings().pay(id);
            return paymentResult(session, id);
        });
        HotelSession session = fresh(date(11, 1));
        session.providers().select(GlobalPayAdapter.ID);
        check(results, "Y2", "3784.50 | declined for limit | PENDING", () -> {
            long id = create(session, 301, date(11, 1), date(11, 21), Membership.REGULAR, Set.of(), true).id();
            try {
                session.bookings().pay(id);
                return "Payment unexpectedly succeeded";
            } catch (PaymentException e) {
                Booking booking = session.bookings().booking(id);
                String decline = e.getMessage().contains("provider limit") ? "declined for limit" : e.getMessage();
                return booking.total() + " | " + decline + " | " + booking.status()
                        + (booking.receipt().isPresent() ? " with a receipt" : "");
            }
        });
        check(results, "Y3", "CONFIRMED via payfast", () -> {
            long id = firstBookingId(session);
            session.providers().select(PayFastAdapter.ID);
            session.bookings().pay(id);
            return paymentResult(session, id);
        });
    }
    private void cancellations(List<ScenarioResult> results) {
        check(results, "R1", "CANCELLED | 174.00", () -> paidCancellation(march(1), false));
        check(results, "R2", "CANCELLED | 87.00", () -> paidCancellation(march(6), false));
        check(results, "R3", "CANCELLED | 0.00", () -> paidCancellation(march(9), false));
        check(results, "R4", "CANCELLED | 1702.56", () -> paidCancellation(fresh(date(6, 30)), true));
        check(results, "R5", "CANCELLED | no refund", () -> {
            HotelSession session = march(1);
            long id = p1(session).id();
            cancel(session, id);
            Booking booking = session.bookings().booking(id);
            return booking.status() + " | " + (booking.refund().isEmpty() ? "no refund" : "refund was paid");
        });
    }
    private void roomsAndLifecycle(List<ScenarioResult> results) {
        check(results, "L1", "Rejected: overlapping dates", () -> {
            HotelSession session = march(1);
            create(session, 201, date(3, 10), date(3, 13), Membership.REGULAR, Set.of(), true);
            return expectRoomRejection(() ->
                    create(session, 201, date(3, 12), date(3, 14), Membership.REGULAR, Set.of(), true),
                    "overlapping dates");
        });
        check(results, "L2", "Accepted: adjacent stays", () -> {
            HotelSession session = march(1);
            Booking first = create(session, 201, date(3, 10), date(3, 13), Membership.REGULAR, Set.of(), true);
            Booking next = create(session, 201, date(3, 13), date(3, 15), Membership.REGULAR, Set.of(), true);
            return first.room().number() == next.room().number() && first.dates().checkOut().equals(next.dates().checkIn())
                    && session.bookings().bookings().size() == 2 ? "Accepted: adjacent stays" : "Unexpected reservation data";
        });
        check(results, "L3", "Rejected: under maintenance", () -> expectRoomRejection(() ->
                create(march(1), 302, date(3, 10), date(3, 13), Membership.REGULAR, Set.of(), true), "under maintenance"));
        check(results, "L4", "Rejected: invalid transition | PENDING", () -> {
            HotelSession session = march(10);
            long id = p1(session).id();
            try {
                session.history().execute(new CheckInCommand(session.bookings(), session.undoStore(), id));
                return "Pending booking was checked in";
            } catch (InvalidStateTransitionException e) {
                return "Rejected: invalid transition | " + session.bookings().booking(id).status();
            }
        });
        check(results, "L5", "CHECKED_OUT | DIRTY | task open | email 4 | SMS 4 | audit 4", () -> {
            HotelSession session = march(10);
            long id = checkOutFlow(session);
            List<BookingAction> actions = List.of(CHECKOUT_FLOW);
            List<BookingAction> email = session.email().delivered().stream().map(event -> event.action()).toList();
            List<BookingAction> sms = session.sms().delivered().stream().map(event -> event.action()).toList();
            List<String> audit = session.audit().entries().stream().map(AuditEntry::action)
                    .filter(action -> action.startsWith("BOOKING_")).toList();
            if (!email.equals(actions) || !sms.equals(actions)
                    || !audit.equals(actions.stream().map(action -> "BOOKING_" + action).toList())) {
                return "Missing or reordered booking events: email=" + email + ", SMS=" + sms + ", audit=" + audit;
            }
            return bookingAndRoom(session, id) + " | " + taskState(session, id)
                    + " | email " + email.size() + " | SMS " + sms.size() + " | audit " + audit.size();
        });
        check(results, "L6", "AVAILABLE | task completed", () -> {
            HotelSession session = march(10);
            long id = checkOutFlow(session);
            session.housekeeping().clean(id);
            return session.bookings().booking(id).room().status() + " | " + taskState(session, id);
        });
        check(results, "L7", "One confirmation email | no SMS", () -> {
            HotelSession session = march(1);
            long id = create(session, 101, date(3, 10), date(3, 13), Membership.REGULAR, Set.of(), false).id();
            session.providers().select(PayFastAdapter.ID);
            session.bookings().pay(id);
            long confirmations = session.email().delivered().stream()
                    .filter(event -> event.bookingId() == id && event.to().orElse(null) == BookingStatus.CONFIRMED).count();
            return confirmations == 1 && session.sms().delivered().isEmpty()
                    ? "One confirmation email | no SMS"
                    : "Confirmation emails " + confirmations + " | SMS " + session.sms().delivered().size();
        });
        check(results, "L8", "Rejected: invalid email", () -> {
            try {
                new Email("ahmad.mail.com");
                return "Invalid email was accepted";
            } catch (InvalidEmailException e) {
            	  return "Rejected: invalid email";
            }
        });
    }
    private void history(List<ScenarioResult> results) {
        HotelSession session = march(10);
        check(results, "U1", "CHECKED_IN | OCCUPIED | no task", () -> {
            long id = checkOutFlow(session);
            session.history().undo();
            return bookingAndRoom(session, id) + " | " + taskState(session, id)
                    + (hasCommandAudit(session, "COMMAND_UNDO", id, "CheckOutCommand") ? "" : " | audit missing");
        });
        check(results, "U2", "CHECKED_OUT | DIRTY | task open", () -> {
            long id = firstBookingId(session);
            session.history().redo();
            return bookingAndRoom(session, id) + " | " + taskState(session, id)
                    + (hasCommandAudit(session, "COMMAND_REDO", id, "CheckOutCommand") ? "" : " | audit missing");
        });
        check(results, "U3", "Refused: refund already paid | CANCELLED | 174.00", () -> {
            HotelSession paid = march(1);
            long cancelled = p1(paid).id();
            paid.providers().select(PayFastAdapter.ID);
            paid.bookings().pay(cancelled);
            cancel(paid, cancelled);
            try {
                paid.history().undo();
                return "A refunded cancellation was undone";
            } catch (UndoUnavailableException e) {
                String reason = e.getMessage().contains("refund has already been paid")
                        ? "Refused: refund already paid" : e.getMessage();
                return reason + " | " + refundResult(paid, cancelled);
            }
        });
    }
    private void check(List<ScenarioResult> results, String id, String expected, Supplier<String> scenario) {
        try {
            results.add(new ScenarioResult(id, expected, scenario.get()));
        } catch (RuntimeException e) {
            results.add(new ScenarioResult(id, expected, e.getClass().getSimpleName() + ": " + e.getMessage()));
        }
    }
    private String expectRoomRejection(Runnable scenario, String cause) {
        try {
            scenario.run();
            return "Booking unexpectedly accepted";
        } catch (RoomNotAvailableException e) {
            return e.getMessage().contains(cause) ? "Rejected: " + cause : e.getMessage();
        }
    }
    private Booking p1(HotelSession session) {
        return create(session, 101, date(3, 10), date(3, 13), Membership.REGULAR, Set.of(), true);
    }
    private Booking p2(HotelSession session) {
        return create(session, 201, date(11, 5), date(11, 7), Membership.SILVER, Set.of(Extra.EXTRA_BED), true);
    }
    private Booking p3(HotelSession session) {
        return create(session, 301, date(7, 1), date(7, 9), Membership.GOLD, SUITE_EXTRAS, true);
    }
    private Booking create(HotelSession session, int room, LocalDate start, LocalDate end,
    		  Membership membership, Set<Extra> extras, boolean phone) {
        Guest guest = new Guest("Test, Guest", new Email("guest@example.com"),
                phone ? Optional.of("+962700000000") : Optional.empty(), membership);
        BookingRequest request = new BookingRequest(guest, room, new DateRange(start, end), extras, "");
        CreateBookingCommand command = new CreateBookingCommand(session.bookings(), session.undoStore(), request);
        session.history().execute(command);
        return session.bookings().booking(command.bookingId());
    }
    private long checkOutFlow(HotelSession session) {
        long id = p1(session).id();
        session.providers().select(PayFastAdapter.ID);
        session.bookings().pay(id);
        session.history().execute(new CheckInCommand(session.bookings(), session.undoStore(), id));
        session.history().execute(new CheckOutCommand(session.bookings(), session.undoStore(), id));
        return id;
    }
    private void cancel(HotelSession session, long id) {
        session.history().execute(new CancelBookingCommand(session.bookings(), session.undoStore(), id));
    }
    private String paidCancellation(HotelSession session, boolean gold) {
        long id = (gold ? p3(session) : p1(session)).id();
        session.providers().select(PayFastAdapter.ID);
        session.bookings().pay(id);
        session.providers().select(GlobalPayAdapter.ID);
        cancel(session, id);
        return refundResult(session, id);
    }
    private String refundResult(HotelSession session, long id) {
        Booking booking = session.bookings().booking(id);
        return booking.status() + " | " + booking.refund().map(refund -> refund.amount().toString()).orElse("0.00");
    }
    private String paymentResult(HotelSession session, long id) {
        Booking booking = session.bookings().booking(id);
        String provider = booking.receipt().map(receipt -> receipt.providerId()).orElse("missing receipt");
        return booking.status() + " via " + provider;
    }
    private long firstBookingId(HotelSession session) {
        return session.bookings().bookings().stream().findFirst().orElseThrow(
                () -> new IllegalStateException("The preceding scenario did not create a booking.")).id();
    }
    private String bookingAndRoom(HotelSession session, long id) {
        Booking booking = session.bookings().booking(id);
        return booking.status() + " | " + booking.room().status();
    }
    private String taskState(HotelSession session, long id) {
        List<HousekeepingTask> tasks = session.housekeeping().tasks();
        if (tasks.isEmpty()) {
            return "no task";
        }
        Booking booking = session.bookings().booking(id);
        HousekeepingTask task = tasks.get(0);
        if (tasks.size() != 1 || task.bookingId() != id || task.roomNumber() != booking.room().number()) {
            return "Unexpected tasks: " + tasks;
        }
        return task.completed() ? "task completed" : "task open";
    }
    private boolean hasCommandAudit(HotelSession session, String action, long id, String command) {
    	
    	 return session.audit().entries().stream().anyMatch(entry ->
         entry.action().equals(action) && entry.bookingId().orElse(-1L) == id && entry.details().equals(command));
}
private HotelSession march(int day) {
 return fresh(date(3, day));
}
private HotelSession fresh(LocalDate day) {
 return sessions.apply(Clock.fixed(day.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC));
}
private LocalDate date(int month, int day) {
 return LocalDate.of(YEAR, month, day);
}
}