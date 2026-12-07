package hotelhub.payment;
import com.thirdparty.PayFastClient;
import hotelhub.error.PaymentException;
import hotelhub.model.Money;
import java.util.Map;
public final class PayFastAdapter implements PaymentGateway {
    public static final String ID = "payfast";
    private static final Map<Integer, String> ERRORS = Map.of(
            402, "invalid amount", 451, "amount exceeds the provider limit");
    private final PayFastClient client;
    private final String merchantKey;
    private final String currency;
    public PayFastAdapter(PayFastClient client, String merchantKey, String currency) {
        this.client = client;
        this.merchantKey = merchantKey;
        this.currency = currency;
    }
    @Override
    public PaymentReceipt charge(long bookingId, Money amount) {
        verify(client.makeTxn(merchantKey, cents(amount), currency), "payment");
        // PayFast supplies a result code but no transaction ID.
        return new PaymentReceipt(ID, "PF-" + bookingId, amount);
    }
    @Override
    public void refund(PaymentReceipt receipt, Money amount) {
        verify(client.reverseTxn(merchantKey, cents(amount)), "refund");
    }
    private long cents(Money amount) {
        try {
            return amount.amount().movePointRight(2).longValueExact();
        } catch (ArithmeticException e) {
            throw new PaymentException("PayFast amount exceeds the supported range.");
        }
    }
    private void verify(int result, String action) {
        if (result != 0) {
            throw new PaymentException("PayFast declined " + action + ": "
                    + ERRORS.getOrDefault(result, "provider rejected the transaction") + ".");
        }
    }
}