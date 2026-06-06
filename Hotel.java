import java.util.HashMap;

public class Hotel {

    private HashMap<String, Room> rooms;
    private HashMap<String, ServiceCategory> servicesCategoryList;

    private String id;
    private String name;
    private String city;
    private int rate;
    private int maxCapacity;
    private String address;
    private int value;

    public Hotel(
            String id, String name, String city,
            int rate, int maxCapacity, String address) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.rate = rate;
        this.maxCapacity = maxCapacity;
        this.address = address;
        this.value = 0;

        rooms = new HashMap<String, Room>();
        servicesCategoryList = new HashMap<String, ServiceCategory>();
    }

    public void setValue(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public String addRoom(Room room) {
        if (isRoomExist(room)) return "duplicate-id";
        rooms.put(room.getId(), room);
        return "success";
    }

    public boolean isRoomExist(Room room) {
        return rooms.get(room.getId()) != null;
    }

    public boolean isRoomExist(String id) {
        return rooms.get(id) != null;
    }

    public Room getRoom(String id) {
        return rooms.get(id);
    }

    public String removeRoom(String id) {
        Room room = rooms.get(id);
        if (room == null) return "not-found";
        if (room.isReserved()) return "not-allowed";

        rooms.remove(id);
        return "success";
    }

    public String addService(ServiceCategory serviceCategory) {
        if (isServiceExist(serviceCategory)) return "duplicate-id";
        servicesCategoryList.put(serviceCategory.getId(), serviceCategory);
        return "success";
    }

    public boolean isServiceExist(ServiceCategory serviceCategory) {
        return servicesCategoryList.get(serviceCategory.getId()) != null;
    }

    public boolean isServiceExist(String id) {
        return servicesCategoryList.get(id) != null;
    }

    public ServiceCategory getServiceCategory(String id) {
        return this.servicesCategoryList.get(id);
    }

    public String removeService(String id) {
        ServiceCategory serviceCategory = servicesCategoryList.get(id);
        if (serviceCategory == null) return "not-found";

        servicesCategoryList.remove(id);
        return "success";
    }

    public String getName() {
        return name;
    }

    public HashMap<String, Room> getRooms() {
        return rooms;
    }

    public String getId() {
        return id;
    }

    public HashMap<String, ServiceCategory> getAllServicesCategory() {
        return servicesCategoryList;
    }
}
