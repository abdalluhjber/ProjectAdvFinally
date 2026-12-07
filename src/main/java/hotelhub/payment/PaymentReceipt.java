package hotelhub.payment;
import hotelhub.model.Money;
public record PaymentReceipt(String providerId, String transactionId, Money amount) {
}