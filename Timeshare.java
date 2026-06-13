import java.time.LocalDate;

public class Timeshare extends Resource {

    private Guest currentGuest;
    private LocalDate timeshareDate;
    private boolean isUsable;

    public Timeshare(
            String id, int value, String hotelId, Category category,
            ResourceType type, String showingName, int maxCapacity) {
        super(id, value, hotelId, category, ResourceType.TIMESHARE, showingName, maxCapacity);
        isUsable = true;
    }

    public void setCurrentGuest(Guest currentGuest) {
        this.currentGuest = currentGuest;
    }

    public void setTimeshareDate(LocalDate timeshareDate) {
        this.timeshareDate = timeshareDate;
    }

    public boolean isUsable() {
        return isUsable;
    }

    public void setUsable(boolean usable) {
        isUsable = usable;
    }

    @Override
    public boolean deleteAllowed() {
        return !isUsable;
    }
}