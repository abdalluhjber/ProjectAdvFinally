package hotelhub.application;

import hotelhub.model.Money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;

public record MonthlyReport(YearMonth month, long bookedRoomNights, long capacityRoomNights,
                            BigDecimal occupancy, Money revenue) {
    public String format() {
        BigDecimal percent = occupancy.movePointRight(2).setScale(2, RoundingMode.HALF_UP);
        return "Monthly report: " + month + System.lineSeparator()
                + "Booked room-nights: " + bookedRoomNights + " / " + capacityRoomNights + System.lineSeparator()
                + "Occupancy: " + percent.toPlainString() + "%" + System.lineSeparator()
                + "Revenue after refunds: " + revenue;
    }
}