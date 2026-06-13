import java.time.*;
import java.util.ArrayList;
import java.util.HashMap;

abstract public class Resource {

    private final String id;
    private final String hotelId;
    private int value;
    private Category category;
    private ResourceType type;
    private String showingName;
    private int maxCapacity;
    private ArrayList<Comment> comments;

    public Resource(
            String id, int value,
            String hotelId, Category category, ResourceType type,
            String showingName, int maxCapacity) {
        this.id = id;
        this.value = value;
        this.hotelId = hotelId;
        this.category = category;
        this.type = type;
        this.showingName = showingName;
        this.maxCapacity = maxCapacity;
        this.comments = new ArrayList<>();
    }

    public void setValue(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public void setType(ResourceType type) {
        this.type = type;
    }

    public void setShowingName(String showingName) {
        this.showingName = showingName;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public String getId() {
        return id;
    }

    public String getHotelId() {
        return hotelId;
    }

    public int calculateCost(String checkoutDateStr, String checkoutTimeStr, Reserve reserve) {
        LocalDate endDate = LocalDate.parse(checkoutDateStr);
        Period durationInNormal = Period.between(reserve.getStartDate(), endDate);
        return getValue() * durationInNormal.getDays();
    }

    abstract public boolean deleteAllowed();

    public void addComment(String comment, Guest guest) {
        comments.add(new Comment(comment, guest, this));
    }

    public String getShowingName() {
        return showingName;
    }

    public Category getCategory() {
        return category;
    }

    public ResourceType getType() {
        return type;
    }
}