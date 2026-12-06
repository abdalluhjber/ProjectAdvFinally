package hotelhub.model;

import java.time.LocalDate;

public record RefundRecord(Money amount, LocalDate paidOn) {
}
