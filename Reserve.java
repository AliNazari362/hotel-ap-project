import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Reserve {

    private static int reserveCount = 0;
    private int reserveId;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate createdDate;
    private LocalTime reserveTime;
    private boolean isActive;
    private Reservable reservedResource;
    private boolean isDone;
    private Guest user;

    public Reserve(
            Guest user, Reservable resource,
            LocalDate startDate, LocalDate endDate, LocalDate createdDate,
            String reserveTime) {
        this.reserveId = ++reserveCount;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdDate = createdDate;
        this.reserveTime = LocalTime.parse(reserveTime);
        this.reservedResource = resource;
        this.user = user;
        this.isDone = false;
        this.isActive = true;
    }

    public static int getReserveCount() {
        return reserveCount;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public boolean isActive() {
        return isActive;
    }

    public boolean isDone() {
        return isDone;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public int getReserveId() {
        return reserveId;
    }

    public int cancel(String cancelDate, String cancelTime) {
        LocalDateTime startDateTime = LocalDateTime.of(startDate, LocalTime.parse("12:00"));
        LocalDateTime cancelDateTime = LocalDateTime.of(LocalDate.parse(cancelDate), LocalTime.parse(cancelTime));
        long duration = Duration.between(cancelDateTime, startDateTime).toHours();
        return duration < 48 ? reservedResource.getValue() : 0;
    }

    public boolean dateEquals(LocalDate date) {
        return !date.isAfter(startDate);
    }

    public void setDone(boolean done) {
        isDone = done;
    }

    public Guest getUser() {
        return user;
    }

    public Resource getReservedResource() {
        return reservedResource;
    }

    public LocalTime getReserveTime() {
        return reserveTime;
    }

    public int calculateCost(String cancelDate, String cancelTime) {
        LocalDateTime startDateTime = LocalDateTime.of(startDate, reserveTime);
        LocalDateTime cancelDateTime = LocalDateTime.of(LocalDate.parse(cancelDate), LocalTime.parse(cancelTime));
        long duration = Duration.between(cancelDateTime, startDateTime).toHours();
        return duration < 48 ? reservedResource.calculateCancelCost() : 0;
    }
}
