package hotelhub.ui;

import hotelhub.application.BookingService;
import hotelhub.application.HousekeepingService;
import hotelhub.application.ReportService;
import hotelhub.command.CommandHistory;
import hotelhub.command.UndoStore;
import hotelhub.notification.AuditLog;
import hotelhub.notification.EmailObserver;
import hotelhub.notification.SmsObserver;
import hotelhub.payment.PaymentProviders;
import hotelhub.pricing.PricingPolicy;
import hotelhub.pricing.PricingService;

import java.util.Locale;
import java.util.Map;

public record HotelSession(BookingService bookings, CommandHistory history, UndoStore undoStore,
                           HousekeepingService housekeeping, ReportService reports, PricingService pricing,
                           Map<String, PricingPolicy> pricingPolicies, PaymentProviders providers,
                           AuditLog audit, EmailObserver email, SmsObserver sms) {
    public HotelSession {
        pricingPolicies = Map.copyOf(pricingPolicies);
    }

    public void selectPricing(String name) {
        PricingPolicy policy = pricingPolicies.get(name.strip().toLowerCase(Locale.ROOT));
        if (policy == null) {
            throw new IllegalArgumentException("Unknown pricing policy. Use standard or ramadan.");
        }
        pricing.usePolicy(policy);
    }
}
