import java.time.LocalDateTime;

public class Service {

    private ServiceCategory serviceCategory;
    private int cost;
    private LocalDateTime startDateTime;
    private Guest guest;
    private int time;
    private boolean isUsed;

    public Service(ServiceCategory serviceCategory, LocalDateTime startDateTime, Guest guest, int time) {
        this.serviceCategory = serviceCategory;
        this.cost = serviceCategory.getCost();
        this.startDateTime = startDateTime;
        this.guest = guest;
        this.time = time;
        this.isUsed = false;
    }

    public ServiceCategory getCategory() {
        return serviceCategory;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public int getCost() {
        return cost * time;
    }
}
