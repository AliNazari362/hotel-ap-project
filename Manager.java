import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;

public class Manager {

    private Staff manager;

    public String isManager(
            String staffId, String pass, HashMap<String, Staff> staffs, Hotel hotel) {
        manager = staffs.get(staffId);
        if (manager == null)
            return "not-found";
        if (!manager.getType().equals("manager") || !manager.getHotelId().equals(hotel.getId()))
            return "permission-denied";
        if (!manager.verifyPass(pass))
            return "invalid-pass";

        return "true";
    }

    public String addRoom(String[] parts, Hotel hotel) {
        Room room = new Room(
                parts[2], parts[3], parts[6],
                Integer.parseInt(parts[4]), Integer.parseInt(parts[5]), parts[7]);
        return hotel.addRoom(room);
    }

    public String editRoom(String[] parts, Hotel hotel) {
        String id = parts[2];
        if (!hotel.isRoomExist(id)) return "not-found";
        Room room = hotel.getRoom(id);

        if (!parts[4].equals("-")) room.setIntId(parts[4]);
        if (!parts[5].equals("-")) room.setMaxCapacity(Integer.parseInt(parts[5]));
        if (!parts[6].equals("-")) room.setCost(Integer.parseInt(parts[6]));
        if (!parts[7].equals("-")) room.setTypeId(parts[7]);
        return "success";
    }

    public String removeRoom(String[] parts, Hotel hotel) {
        return hotel.removeRoom(parts[2]);
    }

    public String addService(String[] parts, Hotel hotel) {
        ServiceCategory serviceCategory = new ServiceCategory(
                parts[2], parts[3], parts[4],
                Integer.parseInt(parts[5]), LocalTime.parse(parts[6]), LocalTime.parse(parts[7]), parts[8]
        );
        return hotel.addService(serviceCategory);
    }

    public String editService(String[] parts, Hotel hotel) {
        String id = parts[2];
        if (!hotel.isServiceExist(id)) return "not-found";
        ServiceCategory serviceCategory = hotel.getServiceCategory(id);

        if (!parts[4].equals("-")) serviceCategory.setName(parts[4]);
        if (!parts[5].equals("-")) serviceCategory.setType(parts[5]);
        if (!parts[6].equals("-")) serviceCategory.setCost(Integer.parseInt(parts[6]));
        if (!parts[7].equals("-")) serviceCategory.setStartTime(LocalTime.parse(parts[7]));
        if (!parts[8].equals("-")) serviceCategory.setEndTime(LocalTime.parse(parts[8]));
        return "success";
    }

    public String removeService(String[] parts, Hotel hotel) {
        return hotel.removeService(parts[2]);
    }

    public String hotelReport(Hotel hotel) {
        int allRoomsCount = hotel.getRooms().size();
        int allRoomsActiveCount = 0;
        int allServicesCount = hotel.getAllServicesCategory().size();

        for (Room room : hotel.getRooms().values())
            if (room.isReserved()) allRoomsActiveCount++;

        int allRoomsEmptyCount = allRoomsCount - allRoomsActiveCount;

        return allRoomsCount + " " + allRoomsActiveCount + " " + allRoomsEmptyCount + " " + allServicesCount;
    }

    public String categoryReport(String roomCategoryId, Hotel hotel) {
        int allWithSpecificCategory = 0;
        int allWithSpecificCategoryAndActive = 0;
        for (Room room : hotel.getRooms().values()) {
            if (room.getTypeId().equals(roomCategoryId)) {
                allWithSpecificCategory++;
                if (room.isReserved())
                    allWithSpecificCategoryAndActive++;
            }
        }
        return allWithSpecificCategory + " " + allWithSpecificCategoryAndActive;
    }

    public ArrayList<Integer> reportOverdueCheckout(Hotel hotel, LocalDateTime overDateTime) {
        ArrayList<Integer> reserveIds = new ArrayList<>();
        for (Room room : hotel.getRooms().values()) {
            for (Reserve reserve : room.getReserves().values()) {
                if (reserve.isDone() && reserve.isActive()) {
                    if (LocalDateTime.of(reserve.getEndDate(), reserve.getReserveTime()).isBefore(overDateTime))
                        reserveIds.add(reserve.getReserveId());
                }
            }
        }
        return reserveIds;
    }
}
