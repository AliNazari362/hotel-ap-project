import java.time.LocalDate;
import java.util.HashMap;

public class Room {

    private String id;
    private String intId;
    private String typeId;
    private int maxCapacity;
    private int cost;
    private String hotelId;
    private HashMap<Integer, Reserve> reserves;

    public Room(String id, String intId, String type, int maxCapacity, int cost, String hotelId) {
        this.id = id;
        this.intId = intId;
        this.maxCapacity = maxCapacity;
        this.cost = cost;
        this.hotelId = hotelId;
        this.reserves = new HashMap<>();
        this.typeId = type;
    }

    public String getId() {
        return id;
    }

    public void setTypeId(String type) {
        this.typeId = type;
    }

    public boolean isReserved() {
        int activeReserves = 0;
        for (Reserve reserve : reserves.values()) {
            if (reserve.isActive())
                activeReserves++;
        }
        return activeReserves > 0;
    }

    public boolean isReservesOverlap(LocalDate startDate, LocalDate endDate) {
        for (Reserve reserve : reserves.values()) {
            if (reserve.isActive()) {
                if (startDate.compareTo(reserve.getEndDate()) <= 0 &&
                        endDate.compareTo(reserve.getStartDate()) >= 0) {
                    return true;
                }
            }
        }
        return false;
    }

    public void addReserve(Reserve reserve) {
        this.reserves.put(reserve.getReserveId(), reserve);
    }

    public void setCost(int cost) {
        this.cost = cost;
    }

    public void setIntId(String intId) {
        this.intId = intId;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public int getCost() {
        return cost;
    }

    public String getTypeId() {
        return typeId;
    }

    public HashMap<Integer, Reserve> getReserves() {
        return reserves;
    }

    public Reserve getReserve(int reserveId) {
        return reserves.get(reserveId);
    }

    public String getIntId() {
        return intId;
    }

    public String getHotelId() {
        return hotelId;
    }
}
