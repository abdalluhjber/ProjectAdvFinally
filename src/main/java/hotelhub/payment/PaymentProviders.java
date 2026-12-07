package hotelhub.payment;
import hotelhub.error.PaymentException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
public final class PaymentProviders {
    private final Map<String, PaymentGateway> providers;
    private volatile String activeProviderId;
    public PaymentProviders(Map<String, PaymentGateway> providers, String initialProvider) {
        this.providers = Map.copyOf(providers);
        select(initialProvider);
    }
    public void select(String providerId) {
        String id = providerId.strip().toLowerCase(Locale.ROOT);
        requireProvider(id);
        activeProviderId = id;
    }
    public String activeProviderId() {
        return activeProviderId;
    }
    public Set<String> providerIds() {
        return providers.keySet();
    }
    public PaymentGateway active() {
        return requireProvider(activeProviderId);
    }
    public PaymentGateway forReceipt(PaymentReceipt receipt) {
        return requireProvider(receipt.providerId());
    }
    private PaymentGateway requireProvider(String id) {
        PaymentGateway provider = providers.get(id);
        if (provider == null) {
            throw new PaymentException("Unknown payment provider: " + id + ". Available: " + providerIds());
        }
        return provider;
    }
}