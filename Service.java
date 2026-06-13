import java.time.LocalDateTime;

public class Service {

    private final ServiceCategory serviceCategory;
    private final LocalDateTime startDateTime;
    private Guest guest;
    private int time;
    private boolean isUsed;

    public Service(ServiceCategory serviceCategory, LocalDateTime startDateTime, Guest guest, int time) {
        this.serviceCategory = serviceCategory;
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
        return serviceCategory.getCost() * time;
    }
}
