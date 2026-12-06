package hotelhub.ui;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;
import hotelhub.application.BookingService;
import hotelhub.application.HousekeepingService;
import hotelhub.application.ReportService;
import hotelhub.application.TextReportWriter;
import hotelhub.command.CommandHistory;
import hotelhub.command.UndoStore;
import hotelhub.inventory.DoubleRoomCreator;
import hotelhub.inventory.RoomFileLoader;
import hotelhub.inventory.SingleRoomCreator;
import hotelhub.inventory.SuiteRoomCreator;
import hotelhub.lifecycle.BookingStates;
import hotelhub.lifecycle.CancelledState;
import hotelhub.lifecycle.CheckedInState;
import hotelhub.lifecycle.CheckedOutState;
import hotelhub.lifecycle.ConfirmedState;
import hotelhub.lifecycle.NoShowState;
import hotelhub.lifecycle.PendingState;
import hotelhub.model.Extra;
import hotelhub.model.Membership;
import hotelhub.notification.AuditLog;
import hotelhub.notification.AuditObserver;
import hotelhub.notification.BookingEventPublisher;
import hotelhub.notification.EmailObserver;
import hotelhub.notification.HousekeepingObserver;
import hotelhub.notification.InMemoryAuditLog;
import hotelhub.notification.SmsObserver;
import hotelhub.payment.GlobalPayAdapter;
import hotelhub.payment.PayFastAdapter;
import hotelhub.payment.PaymentProviders;
import hotelhub.payment.PaymentService;
import hotelhub.persistence.BookingRepository;
import hotelhub.persistence.InMemoryBookingRepository;
import hotelhub.persistence.InMemoryRoomRepository;
import hotelhub.persistence.InMemoryTaskRepository;
import hotelhub.persistence.RoomRepository;
import hotelhub.persistence.TaskRepository;
import hotelhub.pricing.AirportPickupDecorator;
import hotelhub.pricing.BaseRoomPriceCalculator;
import hotelhub.pricing.ExtraBedDecorator;
import hotelhub.pricing.GoldRefundPolicy;
import hotelhub.pricing.LateCheckoutDecorator;
import hotelhub.pricing.PricingPolicy;
import hotelhub.pricing.PricingService;
import hotelhub.pricing.RamadanPricingPolicy;
import hotelhub.pricing.RefundPolicySelector;
import hotelhub.pricing.StandardPricingPolicy;
import hotelhub.pricing.StandardRefundPolicy;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        List<String> arguments = List.of(args);
        if (!arguments.isEmpty() && !arguments.equals(List.of("--acceptance"))) {
            System.err.println("Usage: hotelhub.ui.Main [--acceptance]");
            System.exit(2);
            return;
        }
        try {
            Path configPath = Path.of(System.getProperty("hotelhub.config", "hotelhub.properties"));
            Properties config = loadConfiguration(configPath);
            Path rooms = Path.of(System.getProperty("hotelhub.rooms", "rooms.txt"));
            AcceptanceScenarios acceptance = new AcceptanceScenarios(clock ->
                    newSession(clock, rooms, config, ignored -> { }));
            if (arguments.contains("--acceptance")) {
                if (!acceptance.printResults(System.out)) {
                    System.exit(1);
                }
                return;
            }
            HotelSession session = newSession(applicationClock(), rooms, config, System.out::println);
            new ConsoleMenu(session, acceptance, new Scanner(System.in), System.out).run();
        } catch (IllegalArgumentException | IllegalStateException | DateTimeException | UncheckedIOException e) {
            System.err.println("HotelHub: " + e.getMessage());
            System.exit(2);
        }
    }

    private static HotelSession newSession(Clock clock, Path roomFile, Properties config, Consumer<String> output) {
        Object changesLock = new Object();
        RoomFileLoader loader = new RoomFileLoader(Map.of(
                "SINGLE", new SingleRoomCreator(), "DOUBLE", new DoubleRoomCreator(), "SUITE", new SuiteRoomCreator()));
        RoomRepository rooms = new InMemoryRoomRepository(loader.load(roomFile));
        BookingRepository bookings = new InMemoryBookingRepository();
        TaskRepository tasks = new InMemoryTaskRepository();
        AuditLog audit = new InMemoryAuditLog();

        String currency = config.getProperty("payment.currency", "USD").strip();
        PaymentProviders providers = new PaymentProviders(Map.of(
                PayFastAdapter.ID, new PayFastAdapter(new PayFastClient(),
                        config.getProperty("payment.payfast.merchant-key", "demo-merchant"), currency),
                GlobalPayAdapter.ID, new GlobalPayAdapter(new GlobalPayGateway(),
                        config.getProperty("payment.globalpay.api-token", "demo-token"), currency)),
                config.getProperty("payment.provider", PayFastAdapter.ID));
        RefundPolicySelector refunds = new RefundPolicySelector(
                new StandardRefundPolicy(), Map.of(Membership.GOLD, new GoldRefundPolicy()));
        PaymentService payments = new PaymentService(providers, refunds);

        PricingPolicy standard = new StandardPricingPolicy();
        Map<String, PricingPolicy> policies = Map.of("standard", standard, "ramadan", new RamadanPricingPolicy());
        PricingService pricing = new PricingService(new BaseRoomPriceCalculator(), standard, Map.of(
                Extra.EXTRA_BED, ExtraBedDecorator::new,
                Extra.AIRPORT_PICKUP, AirportPickupDecorator::new,
                Extra.LATE_CHECKOUT, LateCheckoutDecorator::new));

        BookingStates states = new BookingStates(new PendingState(), new ConfirmedState(),
                new CheckedInState(), new CheckedOutState(), new CancelledState(), new NoShowState());
        EmailObserver email = new EmailObserver(output);
        SmsObserver sms = new SmsObserver(output);
        BookingEventPublisher events = new BookingEventPublisher(System.err::println);
        events.register(new HousekeepingObserver(tasks));
        events.register(new AuditObserver(audit));
        events.register(email);
        events.register(sms);

        BookingService bookingService = new BookingService(
                bookings, rooms, pricing, payments, states, events, clock, new AtomicLong(1)::getAndIncrement, changesLock);
        UndoStore undoStore = new UndoStore(bookings, rooms, tasks, states, events, clock, changesLock);
        return new HotelSession(bookingService, new CommandHistory(audit, clock, changesLock), undoStore,
                new HousekeepingService(rooms, tasks, changesLock),
                new ReportService(bookings, rooms, new TextReportWriter(), changesLock),
                pricing, policies, providers, audit, email, sms);
    }

    private static Properties loadConfiguration(Path path) {
        Properties config = new Properties();
        try (Reader reader = Files.newBufferedReader(path)) {
            config.load(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read configuration " + path + ".", e);
        }
        return config;
    }

    private static Clock applicationClock() {
        ZoneId zone = ZoneId.systemDefault();
        String date = System.getProperty("hotelhub.date");
        return date == null ? Clock.system(zone)
                : Clock.fixed(LocalDate.parse(date).atStartOfDay(zone).toInstant(), zone);
    }
}
