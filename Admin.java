import java.util.ArrayList;
import java.util.HashMap;

public class Admin {

    private Staff admin;

    public Admin(HashMap<String, Staff> staffs) {
        admin = new Staff(
                "admin", "AdminPass",
                null, null, null,
                null, null, "admin", null
        );
        staffs.put("admin", admin);
    }

    public String isAdmin(String staffId, String pass, HashMap<String, Staff> staffs, HashMap<String, Guest> guests) {
        admin = staffs.get(staffId);
        if (admin == null) {
            Guest guest = guests.get(staffId);
            if (guest == null) return "not-found";
            else {
                if (guest.verifyPass(pass))
                    return "permission-denied";
                else
                    return "invalid-pass";
            }
        }
        if (!admin.getType().equals("admin"))
            return "permission-denied";
        if (!admin.verifyPass(pass))
            return "invalid-pass";
        return "true";
    }

    public String addHotel(String[] parts, HashMap<String, Hotel> hotels) {
        String id = parts[2];
        if (hotels.get(id) != null) return "duplicate-id";

        Hotel newHotel = new Hotel(
                id, parts[3], parts[4],
                Integer.parseInt(parts[5]), Integer.parseInt(parts[6]),
                parts[7]);
        hotels.put(id, newHotel);
        return "success";
    }

    public String addRoomCategory(String[] parts, HashMap<String, RoomCategory> roomCategory) {
        String id = parts[2];
        if (roomCategory.get(id) != null) return "duplicate-id";

        RoomCategory newCategory = new RoomCategory(id, parts[3], parts[4]);
        roomCategory.put(id, newCategory);
        return "success";
    }

    public String addGuest(String[] parts, HashMap<String, Guest> guests) {
        String id = parts[2];
        if (guests.get(id) != null) return "duplicate-id";

        Guest newGuest = new Guest(id, parts[3], parts[4], parts[5], parts[6], parts[7], parts[8]);
        guests.put(id, newGuest);
        return "success";
    }

    public String editGuest(String[] parts, HashMap<String, Guest> guests) {
        String id = parts[2];
        Guest guest = guests.get(id);
        if (guest == null) return "not-found";

        if (!parts[3].equals("-")) guest.setPass(parts[3]);
        if (!parts[4].equals("-")) guest.setFirstName(parts[4]);
        if (!parts[5].equals("-")) guest.setLastName(parts[5]);
        if (!parts[6].equals("-")) guest.setCodeNumber(parts[6]);
        if (!parts[7].equals("-")) guest.setPhoneNumber(parts[7]);
        if (!parts[8].equals("-")) guest.setNationality(parts[8]);
        return "success";
    }

    public String removeGuest(String[] parts, HashMap<String, Guest> guests) {
        String id = parts[2];
        Guest guest = guests.get(id);
        if (guest == null) return "not-found";
        if (guest.isActiveReserveExist() || !guest.isPaymentDone())
            return "not-allowed";

        guests.remove(id);
        return "success";
    }

    public String addStaff(String[] parts, HashMap<String, Staff> staffs, HashMap<String, Guest> guests) {
        String id = parts[2];
        if (staffs.get(id) != null || guests.get(id) != null) return "duplicate-id";

        Staff newStaff = new Staff(
                id, parts[3], parts[4], parts[5],
                parts[6], parts[7], parts[8], parts[9], parts[10]);
        staffs.put(id, newStaff);
        return "success";
    }

    public String editStaff(String[] parts, HashMap<String, Staff> staffs) {
        String id = parts[2];
        Staff staff = staffs.get(id);
        if (staff == null) return "not-found";

        if (!parts[3].equals("-")) staff.setPass(parts[3]);
        if (!parts[4].equals("-")) staff.setFirstName(parts[4]);
        if (!parts[5].equals("-")) staff.setLastName(parts[5]);
        if (!parts[6].equals("-")) staff.setCodeNumber(parts[6]);
        if (!parts[7].equals("-")) staff.setBirthYear(parts[7]);
        if (!parts[8].equals("-")) staff.setAddress(parts[8]);
        return "success";
    }

    public String removeStaff(String[] parts, HashMap<String, Staff> staffs) {
        String id = parts[2];
        if (staffs.get(id) == null) return "not-found";
        staffs.remove(id);
        return "success";
    }

    public int reportRevenue(HashMap<String, Hotel> hotels) {
        int revenue = 0;
        ArrayList<Integer> revenues = new ArrayList<>();
        for (Hotel hotel : hotels.values()) {
            revenue += hotel.getValue();
        }
        return revenue;
    }
}
