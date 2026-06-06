import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Reserve {

    private static int reserveCount = 1;
    private int reserveId;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate createdTime;
    private LocalTime reserveTime;
    private boolean isActive;
    private Room reservedRoom;
    private boolean isDone;
    private Guest user;

    public Reserve(
            Guest user, Room room,
            LocalDate startDate, LocalDate endDate, LocalDate createdDate,
            String startTime) {
        this.reserveId = reserveCount;
        reserveCount++;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdTime = createdDate;
        this.reserveTime = LocalTime.parse(startTime);
        this.reservedRoom = room;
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
        return duration < 48 ? reservedRoom.getCost() : 0;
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

    public Room getReservedRoom() {
        return reservedRoom;
    }

    public LocalTime getReserveTime() {
        return reserveTime;
    }
}
