public class VipHall extends Resource {

    public VipHall(
            String id, int value, String hotelId, Category category,
            ResourceType type, String showingName, int maxCapacity) {
        super(id, value, hotelId, category, type, showingName, maxCapacity);
    }

    @Override
    public boolean deleteAllowed() {
        return true;
    }
}
