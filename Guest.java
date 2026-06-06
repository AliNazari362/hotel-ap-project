import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;

class TransactionLog {
    private int amount;
    private LocalDateTime dateTime;
    private String type;

    TransactionLog(int amount, LocalDateTime dateTime, String type) {
        this.amount = amount;
        this.dateTime = dateTime;
        this.type = type;
    }

    @Override
    public String toString() {
        return dateTime.toLocalDate() + " " + dateTime.toLocalTime() +
                " " + type + " = " + amount;
    }
}

public class Guest {

    private String userId;
    private String pass;
    private String firstName;
    private String lastName;
    private String codeNumber;
    private String phoneNumber;
    private String nationality;
    private int credit;
    private HashMap<Integer, Reserve> reserves;
    private ArrayList<Service> services;
    private Room currentRoom;
    private ArrayList<TransactionLog> transactions;

    public Guest(
            String userId, String pass,
            String firstName, String lastName,
            String codeNumber, String phoneNumber,
            String nationality) {

        this.userId = userId;
        this.pass = pass;
        this.firstName = firstName;
        this.lastName = lastName;
        this.codeNumber = codeNumber;
        this.phoneNumber = phoneNumber;
        this.nationality = nationality;
        this.credit = 0;
        this.reserves = new HashMap<>();
        this.services = new ArrayList<>();
        this.transactions = new ArrayList<>();
    }

    public String getUserId() {
        return userId;
    }

    public boolean isActiveReserveExist() {
        return activeReservesLen() > 0;
    }

    public boolean isPaymentDone() {
        return credit >= 0;
    }

    public void setCredit(int credit) {
        this.credit = credit;
    }

    public int getCredit() {
        return credit;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setCodeNumber(String codeNumber) {
        this.codeNumber = codeNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public boolean verifyPass(String pass) {
        return this.pass.equals(pass);
    }

    private int activeReservesLen() {
        int activeReserves = 0;
        for (Reserve reserve : reserves.values()) {
            if (reserve.isActive() && reserve.isDone())
                activeReserves++;
        }
        return activeReserves;
    }

    public void setCurrentRoom(Room currentRoom) {
        this.currentRoom = currentRoom;
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public String getName() {
        return firstName + " " + lastName;
    }

    private ArrayList<LocalDate> checkDateIsValid(String startDateStr, String endDateStr, String createdDateStr) {
        LocalDate createdDate = LocalDate.parse(createdDateStr);
        LocalDate startDate = LocalDate.parse(startDateStr);
        LocalDate endDate = LocalDate.parse(endDateStr);

        if (createdDate.compareTo(startDate) > 0 || startDate.compareTo(endDate) > 0)
            return null;

        ArrayList<LocalDate> localDates = new ArrayList<>();
        localDates.add(createdDate);
        localDates.add(startDate);
        localDates.add(endDate);

        return localDates;
    }

    public String reserve(String[] parts, Hotel hotel) {
        String roomId = parts[3];
        if (!hotel.isRoomExist(roomId)) return "not-found";
        Room room = hotel.getRoom(roomId);
        if (isPaymentDone() && activeReservesLen() < 3) {
            ArrayList<LocalDate> localDates = checkDateIsValid(parts[4], parts[5], parts[6]);
            if (localDates == null || room.isReservesOverlap(localDates.get(1), localDates.get(2)))
                return "not-allowed";

            LocalDateTime startDateTime = localDates.get(1).atStartOfDay();
            LocalDateTime endDateTime = localDates.get(2).atStartOfDay();
            if (Duration.between(startDateTime, endDateTime).compareTo(Duration.ofDays(1)) < 0)
                return "not-allowed";

            Reserve reserve = new Reserve(this, room, localDates.get(1), localDates.get(2), localDates.get(0), parts[7]);
            reserves.put(reserve.getReserveId(), reserve);
            room.addReserve(reserve);
            return "success " + reserve.getReserveId();

        } else return "not-allowed";
    }

    public String cancelReserve(String[] parts) {
        int reserveId = Integer.parseInt(parts[2]);
        Reserve reserve = reserves.get(reserveId);
        if (reserve == null) return "not-found";
        if (!reserve.isActive() || reserve.isDone()) return "not-allowed";

        reserve.setActive(false);
        int resultOfCanceling = reserve.cancel(parts[3], parts[4]);
        if (resultOfCanceling > 0) {
            credit -= resultOfCanceling;
            return "" + resultOfCanceling;
        } else return "success";
    }

    public String pay(String[] parts) {
        int cost = Integer.parseInt(parts[2]);
        if (cost <= 0) return "not-allowed";
        this.credit += cost;
        LocalDateTime dateTime = LocalDateTime.of(LocalDate.parse(parts[3]), LocalTime.parse(parts[4]));
        transactions.add(new TransactionLog(cost, dateTime, "Pay"));
        return "success";
    }

    public String viewBalance() {
        StringBuilder details = new StringBuilder();
        for (int i = 0; i < transactions.size(); i++) {
            details.append(transactions.get(i));
            if (i != transactions.size() - 1) details.append("\n");
        }
        return credit + "\n" + details;
    }

    public String useService(String[] parts, Hotel hotel) {
        ServiceCategory serviceCategory = hotel.getServiceCategory(parts[3]);
        if (serviceCategory == null) return "not-found";

        int time = Integer.parseInt(parts[4]);
        LocalDate dateService = LocalDate.parse(parts[5]);
        LocalTime timeService = LocalTime.parse(parts[6]);
        LocalDateTime dateTimeService = LocalDateTime.of(dateService, timeService);

        if (currentRoom == null || !currentRoom.getHotelId().equals(hotel.getId())
                || time > 4 || time < 1 || !serviceCategory.timeValidation(timeService))
            return "not-allowed";

        for (Service service : services) {
            if (service.getCategory().getId().equals(serviceCategory.getId())) {
                if (service.getStartDateTime().toLocalDate().isEqual(dateService)) {
                    return "not-allowed";
                }
            }
        }
        services.add(new Service(serviceCategory, dateTimeService, this, time));
        return "success";
    }

    public void addTransaction(TransactionLog log) {
        transactions.add(log);
    }

    public ArrayList<Service> getServices() {
        return services;
    }

    public HashMap<Integer, Reserve> getReserves() {
        return reserves;
    }
}

