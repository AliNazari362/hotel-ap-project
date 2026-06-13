import java.time.LocalTime;

public class ServiceCategory {

    private String id;
    private String name;
    private String type;
    private String hotelId;
    private int cost;
    private LocalTime startTime;
    private LocalTime endTime;

    public ServiceCategory(
            String id, String name, String type, int cost,
            LocalTime startTime, LocalTime endTime, String hotelId) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.cost = cost;
        this.startTime = startTime;
        this.endTime = endTime;
        this.hotelId = hotelId;
    }

    public String getId() {
        return id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setCost(int cost) {
        this.cost = cost;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public boolean timeValidation(String timeStr) {
        LocalTime time = LocalTime.parse(timeStr);
        if (startTime.isBefore(endTime)) {
            return time.isAfter(startTime) && time.isBefore(endTime);
        } else {
            if (time.isAfter(startTime))
                return time.isBefore(LocalTime.parse("00:00"));
            else
                return time.isBefore(endTime);
        }
    }

    public int getCost() {
        return cost;
    }
}
