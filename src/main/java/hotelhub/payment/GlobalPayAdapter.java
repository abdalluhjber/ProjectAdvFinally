package hotelhub.payment;
import com.thirdparty.GlobalPayGateway;
import hotelhub.error.PaymentException;
import hotelhub.model.Money;
import java.util.Map;
public final class GlobalPayAdapter implements PaymentGateway {
    public static final String ID = "globalpay";
    private static final Map<String, String> DECLINES = Map.of(
            "DECLINED: invalid amount", "invalid amount",
            "DECLINED: over limit", "amount exceeds the provider limit");
    private final GlobalPayGateway gateway;
    private final String apiToken;
    private final String currency;
    public GlobalPayAdapter(GlobalPayGateway gateway, String apiToken, String currency) {
        this.gateway = gateway;
        this.apiToken = apiToken;
        this.currency = currency;
    }
    @Override
    public PaymentReceipt charge(long bookingId, Money amount) {
        try {
            String transaction = gateway.charge(apiToken, amount.amount(), currency, "booking-" + bookingId);
            return new PaymentReceipt(ID, transaction, amount);
        } catch (GlobalPayGateway.GlobalPayException e) {
            throw new PaymentException("GlobalPay declined payment: "
                    + DECLINES.getOrDefault(e.getMessage(), "provider rejected the transaction") + ".");
        }
    }
    @Override
    public void refund(PaymentReceipt receipt, Money amount) {
        try {
            gateway.refund(apiToken, receipt.transactionId(), amount.amount());
        } catch (GlobalPayGateway.GlobalPayException e) {
            throw new PaymentException("GlobalPay declined the refund.");
        }
    }
}