import java.time.LocalDate;
import java.util.HashMap;

abstract public class Reservable extends Resource {

    private HashMap<Integer, Reserve> reserves;
    private boolean isReserved;

    public Reservable(
            String id, int value, String hotelId, Category category,
            ResourceType type, String showingName, int maxCapacity) {
        super(id, value, hotelId, category, type, showingName, maxCapacity);
        reserves = new HashMap<>();
    }

    public boolean isReserved() {
        return isReserved;
    }

    public void setReserved(boolean reserved) {
        isReserved = reserved;
    }

    public boolean isReservesOverlap(LocalDate startDate, LocalDate endDate) {
        for (Reserve reserve : reserves.values()) {
            if (reserve.isActive()) {
                if (!startDate.isAfter(reserve.getEndDate()) &&
                        !endDate.isBefore(reserve.getStartDate())) {
                    return true;
                }
            }
        }
        return false;
    }

    public void addReserve(Reserve reserve) {
        reserves.put(reserve.getReserveId(), reserve);
    }

    public Reserve getReserve(Integer reserveId) {
        return reserves.get(reserveId);
    }

    abstract public int calculateCancelCost();

    public HashMap<Integer, Reserve> getReserves() {
        return reserves;
    }

    @Override
    public boolean deleteAllowed() {
        for (Reserve reserve : reserves.values()) {
            if (reserve.isActive())
                return false;
        }
        return true;
    }
}
