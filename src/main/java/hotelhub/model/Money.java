package hotelhub.model;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
public record Money(BigDecimal amount) {
    public Money {
        amount = Objects.requireNonNull(amount, "Amount is required.").setScale(2, RoundingMode.HALF_UP);
    }
    public static Money of(BigDecimal amount) {
        return new Money(amount);
    }
    @Override
    public String toString() {
        return amount.toPlainString();
    }
}