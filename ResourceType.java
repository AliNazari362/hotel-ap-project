public enum ResourceType {
    STANDARD {
        @Override
        public Resource create(
                String id, int value, String hotelId, Category category,
                ResourceType type, String showingName, int maxCapacity) {
            return new StandardRoom(
                    id, value, hotelId, category, type, showingName, maxCapacity);
        }
    },
    SUITE {
        @Override
        public Resource create(
                String id, int value, String hotelId, Category category,
                ResourceType type, String showingName, int maxCapacity) {
            return new Suite(
                    id, value, hotelId, category, type, showingName, maxCapacity);
        }
    },
    VIP_HALL {
        @Override
        public Resource create(
                String id, int value, String hotelId, Category category,
                ResourceType type, String showingName, int maxCapacity) {
            return new VipHall(
                    id, value, hotelId, category, type, showingName, maxCapacity);
        }
    },
    TIMESHARE {
        @Override
        public Resource create(
                String id, int value, String hotelId, Category category,
                ResourceType type, String showingName, int maxCapacity) {
            return new Timeshare(
                    id, value, hotelId, category, type, showingName, maxCapacity);
        }
    };

    public abstract Resource create(
            String id, int value, String hotelId, Category category,
            ResourceType type, String showingName, int maxCapacity);
}
