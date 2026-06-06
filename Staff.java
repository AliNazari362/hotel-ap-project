import java.time.*;
import java.util.ArrayList;
import java.util.HashMap;

public class Staff {

    private String staffId;
    private String pass;
    private String firstName;
    private String lastName;
    private String codeNumber;
    private String birthYear;
    private String address;
    private String type;
    private String hotelId;

    public Staff(
            String staffId, String pass,
            String firstName, String lastName,
            String codeNumber, String birthYear,
            String address, String type, String hotelId) {
        this.staffId = staffId;
        this.pass = pass;
        this.firstName = firstName;
        this.lastName = lastName;
        this.codeNumber = codeNumber;
        this.birthYear = birthYear;
        this.address = address;
        this.type = type;
        this.hotelId = hotelId;
    }

    public String getType() {
        return type;
    }

    public boolean verifyPass(String pass) {
        return this.pass.equals(pass);
    }

    public String getStaffId() {
        return staffId;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public void setCodeNumber(String codeNumber) {
        this.codeNumber = codeNumber;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setBirthYear(String birthYear) {
        this.birthYear = birthYear;
    }

    public ArrayList<String> searchGuest(String word, HashMap<String, Guest> guests) {
        ArrayList<String> guestIds = new ArrayList<>();
        word = word.toLowerCase();
        for (Guest guest : guests.values()) {
            if (guest.getName().toLowerCase().contains(word)) {
                guestIds.add(guest.getUserId());
            }
        }

        return guestIds;
    }

    public String checkIn(String[] parts, Hotel hotel) {
        Room room = hotel.getRoom(parts[3]);
        if (room == null) return "not-found";

        int reserveId = Integer.parseInt(parts[4]);
        Reserve reserve = room.getReserve(reserveId);
        if (reserve == null) return "not-found";

        if (!reserve.isActive() || reserve.isDone() ||
                !LocalDate.parse(parts[5]).isEqual(reserve.getStartDate()) ||
                LocalTime.parse(parts[6]).isBefore(reserve.getReserveTime()))
            return "not-allowed";

        reserve.setDone(true);
        reserve.setActive(true);
        room.addReserve(reserve);
        reserve.getUser().setCurrentRoom(room);
        return "success";
    }

    public String checkout(String[] parts, Hotel hotel) {
        Room room = hotel.getRoom(parts[3]);
        if (room == null) return "not-found";

        Reserve reserve = room.getReserve(Integer.parseInt(parts[4]));
        if (reserve == null) return "not-found";
        if (!reserve.isDone()) return "not-allowed";
        reserve.setActive(false);

        Guest user = reserve.getUser();
        LocalDate endDate = reserve.getEndDate();
        LocalDateTime checkoutTime = LocalDateTime.of(LocalDate.parse(parts[5]), LocalTime.parse(parts[6]));
        Period durationInNormal = Period.between(reserve.getStartDate(), endDate);
        LocalDateTime endDateTime = LocalDateTime.of(endDate, LocalTime.parse("12:00"));
        Duration duration = Duration.between(endDateTime, checkoutTime);

        int roomCost = room.getCost();
        int cost = durationInNormal.getDays() * roomCost;
        if (!checkoutTime.isBefore(endDateTime))
            cost += duration.toHoursPart() >= 1 ? 1.5 * roomCost : 0;

        for (Service service : user.getServices())
            cost += service.getCost();

        user.setCredit(user.getCredit() - cost);
        hotel.setValue(hotel.getValue() + cost);
        user.addTransaction(new TransactionLog(cost, checkoutTime, "Check-out"));

        return "" + (cost);
    }

    public String getHotelId() {
        return hotelId;
    }
}
