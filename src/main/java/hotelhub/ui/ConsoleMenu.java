package hotelhub.ui;

import hotelhub.application.BookingRequest;
import hotelhub.application.MonthlyReport;
import hotelhub.command.CancelBookingCommand;
import hotelhub.command.CheckInCommand;
import hotelhub.command.CheckOutCommand;
import hotelhub.command.CreateBookingCommand;
import hotelhub.model.Booking;
import hotelhub.model.DateRange;
import hotelhub.model.Email;
import hotelhub.model.Extra;
import hotelhub.model.Guest;
import hotelhub.model.Membership;

import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.EnumSet;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;

public final class ConsoleMenu {
    private final HotelSession session;
    private final AcceptanceScenarios acceptance;
    private final Scanner input;
    private final PrintStream output;

    public ConsoleMenu(HotelSession session, AcceptanceScenarios acceptance, Scanner input, PrintStream output) {
        this.session = session;
        this.acceptance = acceptance;
        this.input = input;
        this.output = output;
    }

    public void run() {
        try {
            while (true) {
                output.println("""
                        === HotelHub ===
                        1. Receptionist
                        2. Housekeeping
                        3. Manager
                        4. Run acceptance scenarios
                        0. Exit""");
                switch (ask("Choose: ")) {
                    case "1" -> receptionistMenu();
                    case "2" -> housekeepingMenu();
                    case "3" -> managerMenu();
                    case "4" -> acceptance.printResults(output);
                    case "0" -> { return; }
                    default -> output.println("Choose a listed option.");
                }
            }
        } catch (NoSuchElementException endOfInput) {
            output.println();
        }
    }

    private void receptionistMenu() {
        while (true) {
            output.println("""
                    === Receptionist ===
                    1. Create booking
                    2. Pay booking
                    3. Check in
                    4. Check out
                    5. Cancel booking
                    6. Mark no-show
                    7. Undo
                    8. Redo
                    9. List bookings
                    10. List rooms
                    0. Back""");
            String choice = ask("Choose: ");
            if (choice.equals("0")) {
                return;
            }
            try {
                switch (choice) {
                    case "1" -> createBooking();
                    case "2" -> {
                        long id = bookingId();
                        session.bookings().pay(id);
                        showBooking(session.bookings().booking(id));
                    }
                    case "3" -> {
                        long id = bookingId();
                        session.history().execute(new CheckInCommand(session.bookings(), session.undoStore(), id));
                        showBooking(session.bookings().booking(id));
                    }
                    case "4" -> {
                        long id = bookingId();
                        session.history().execute(new CheckOutCommand(session.bookings(), session.undoStore(), id));
                        showBooking(session.bookings().booking(id));
                    }
                    case "5" -> {
                        long id = bookingId();
                        session.history().execute(new CancelBookingCommand(session.bookings(), session.undoStore(), id));
                        Booking booking = session.bookings().booking(id);
                        showBooking(booking);
                        output.println("Refund: " + booking.refund().map(record -> record.amount().toString()).orElse("0.00"));
                    }
                    case "6" -> {
                        long id = bookingId();
                        session.bookings().markNoShow(id);
                        showBooking(session.bookings().booking(id));
                    }
                    case "7" -> {
                        session.history().undo();
                        output.println("Action undone.");
                    }
                    case "8" -> {
                        session.history().redo();
                        output.println("Action redone.");
                    }
                    case "9" -> session.bookings().bookings().forEach(this::showBooking);
                    case "10" -> showRooms();
                    default -> output.println("Choose a listed option.");
                }
            } catch (IllegalArgumentException | IllegalStateException | DateTimeException e) {
                showError(e);
            }
        }
    }

    private void housekeepingMenu() {
        while (true) {
            output.println("""
                    === Housekeeping ===
                    1. List tasks
                    2. Mark room cleaned
                    0. Back""");
            String choice = ask("Choose: ");
            if (choice.equals("0")) {
                return;
            }
            try {
                switch (choice) {
                    case "1" -> session.housekeeping().tasks().forEach(task ->
                            output.printf("Booking #%d | Room %d | %s%n",
                                    task.bookingId(), task.roomNumber(), task.completed() ? "Completed" : "Open"));
                    case "2" -> {
                        session.housekeeping().clean(bookingId());
                        output.println("Task completed. Room is AVAILABLE.");
                    }
                    default -> output.println("Choose a listed option.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                showError(e);
            }
        }
    }

    private void managerMenu() {
        while (true) {
            output.println("""
                    === Manager ===
                    1. Select pricing policy
                    2. Select payment provider
                    3. Print and export monthly report
                    4. View audit log
                    0. Back""");
            String choice = ask("Choose: ");
            if (choice.equals("0")) {
                return;
            }
            try {
                switch (choice) {
                    case "1" -> {
                        String name = ask("Policy (standard / ramadan): ");
                        session.selectPricing(name);
                        output.println("Pricing policy selected for new bookings: " + name);
                    }
                    case "2" -> {
                        String name = ask("Provider " + session.providers().providerIds() + ": ");
                        session.providers().select(name);
                        output.println("Active payment provider: " + session.providers().activeProviderId());
                    }
                    case "3" -> report();
                    case "4" -> session.audit().entries().forEach(entry ->
                            output.printf("%s | %s | %s%n", entry.time(), entry.action(), entry.details()));
                    default -> output.println("Choose a listed option.");
                }
            } catch (IllegalArgumentException | IllegalStateException | DateTimeException | UncheckedIOException e) {
                showError(e);
            }
        }
    }

    private void createBooking() {
        showRooms();
        int room = Integer.parseInt(ask("Room number: "));
        String name = ask("Guest name: ");
        Email email = new Email(ask("Email: "));
        String phone = ask("Phone (optional): ");
        Membership membership = Membership.valueOf(ask("Membership (REGULAR / SILVER / GOLD): ").toUpperCase(Locale.ROOT));
        DateRange dates = new DateRange(LocalDate.parse(ask("Check-in (YYYY-MM-DD): ")),
                LocalDate.parse(ask("Check-out (YYYY-MM-DD): ")));
        Set<Extra> extras = EnumSet.noneOf(Extra.class);
        if (yes("Add extra bed? (y/n): ")) { extras.add(Extra.EXTRA_BED); }
        if (yes("Add airport pickup? (y/n): ")) { extras.add(Extra.AIRPORT_PICKUP); }
        if (yes("Add late checkout? (y/n): ")) { extras.add(Extra.LATE_CHECKOUT); }
        String requests = ask("Special requests (optional): ");
        Guest guest = new Guest(name, email, Optional.of(phone), membership);
        CreateBookingCommand command = new CreateBookingCommand(session.bookings(), session.undoStore(),
                new BookingRequest(guest, room, dates, extras, requests));
        session.history().execute(command);
        showBooking(session.bookings().booking(command.bookingId()));
    }

    private void report() {
        YearMonth month = YearMonth.parse(ask("Month (YYYY-MM): "));
        String destination = ask("Output file (Enter for report-" + month + ".txt): ");
        Path path = Path.of(destination.isEmpty() ? "report-" + month + ".txt" : destination);
        MonthlyReport report = session.reports().export(month, path);
        output.println(report.format());
        output.println("Exported to " + path.toAbsolutePath());
    }

    private boolean yes(String prompt) {
        String answer = ask(prompt).toLowerCase(Locale.ROOT);
        if (!answer.equals("y") && !answer.equals("n")) {
            throw new IllegalArgumentException("Answer y or n.");
        }
        return answer.equals("y");
    }

    private long bookingId() {
        return Long.parseLong(ask("Booking ID: "));
    }

    private void showRooms() {
        session.bookings().rooms().forEach(room ->
                output.printf("%d | %s | %s%n", room.number(), room.type(), room.status()));
    }

    private void showBooking(Booking booking) {
        output.printf("#%d | %s | Room %d | %s to %s | %s | Total %s%n",
                booking.id(), booking.guest().name(), booking.room().number(), booking.dates().checkIn(),
                booking.dates().checkOut(), booking.status(), booking.total());
        if (!booking.extras().isEmpty() || !booking.specialRequests().isBlank()) {
            output.printf(" Extras: %s | Special requests: %s%n", booking.extras(), booking.specialRequests());
        }
    }

    private String ask(String prompt) {
        output.print(prompt);
        return input.nextLine().strip();
    }

    private void showError(RuntimeException exception) {
        output.println("Error: " + exception.getMessage());
    }
}