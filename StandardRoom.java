import java.time.*;
import java.util.HashMap;

public class StandardRoom extends Reservable {

    public StandardRoom(
            String id, int value, String hotelId, Category category,
            ResourceType type, String showingName, int maxCapacity) {
        super(id, value, hotelId, category, type, showingName, maxCapacity);
    }

    @Override
    public int calculateCancelCost() {
        return getValue();
    }

    @Override
    public int calculateCost(String checkoutDateStr, String checkoutTimeStr, Reserve reserve) {
        LocalDateTime checkoutDateTime = LocalDateTime.of(LocalDate.parse(checkoutDateStr),
                LocalTime.parse(checkoutTimeStr));
        LocalDateTime endDateTime = LocalDateTime.of(reserve.getEndDate(), LocalTime.parse("12:00"));
        Duration duration = Duration.between(endDateTime, checkoutDateTime);

        int cost = super.calculateCost(checkoutDateStr, checkoutTimeStr, reserve);
        if (!checkoutDateTime.isBefore(endDateTime))
            cost += duration.toHoursPart() >= 1 ? (int) (1.5 * getValue()) : 0;

        return cost;
    }
}