import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;

public class Guest extends Person {

    private String phoneNumber;
    private String nationality;
    private int credit;
    private Resource currentResource;

    private HashMap<Integer, Reserve> reserves;
    private ArrayList<Service> services;
    private ArrayList<Transaction> transactions;

    public Guest(
            String userId, String pass,
            String firstName, String lastName,
            String nationalCode, String phoneNumber,
            String nationality, UserType userType) {

        super(userId, pass, firstName, lastName, nationalCode, userType);
        this.phoneNumber = phoneNumber;
        this.nationality = nationality;
        this.credit = 0;
        this.reserves = new HashMap<>();
        this.services = new ArrayList<>();
        this.transactions = new ArrayList<>();
    }

    public void setCredit(int credit) {
        this.credit = credit;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public int getCredit() {
        return credit;
    }

    public int activeReservesLen() {
        int activeReserves = 0;
        for (Reserve reserve : reserves.values()) {
            if (reserve.isActive() && reserve.isDone())
                activeReserves++;
        }
        return activeReserves;
    }

    private HashMap<String, LocalDate> prepareDate(String startDateStr, String endDateStr, String createdDateStr) {
        LocalDate createdDate = LocalDate.parse(createdDateStr);
        LocalDate startDate = LocalDate.parse(startDateStr);
        LocalDate endDate = LocalDate.parse(endDateStr);

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atStartOfDay();
        if (Duration.between(startDateTime, endDateTime).compareTo(Duration.ofDays(1)) < 0) return null;
        if (createdDate.isAfter(startDate) || startDate.isAfter(endDate)) return null;

        HashMap<String, LocalDate> localDates = new HashMap<>();
        localDates.put("created-date", createdDate);
        localDates.put("start-date", startDate);
        localDates.put("end-date", endDate);

        return localDates;
    }

    public String reserve(
            String startDate, String endDate, String createdDate,
            String reserveTime, Reservable reservableResource) {
        if (credit >= 0 && activeReservesLen() < 3) {
            HashMap<String, LocalDate> localDates = prepareDate(startDate, endDate, createdDate);
            if (localDates == null || reservableResource.isReservesOverlap(
                    localDates.get("start-date"), localDates.get("end-date")))
                return "" + Response.NOT_ALLOWED;

            Reserve reserve = new Reserve(
                    this, reservableResource, localDates.get("start-date"), localDates.get("end-date"),
                    localDates.get("created-date"), reserveTime);
            reserves.put(reserve.getReserveId(), reserve);
            reservableResource.addReserve(reserve);
            return Response.SUCCESS + " " + reserve.getReserveId();

        } else return "" + Response.NOT_ALLOWED;
    }

    public String cancelReserve(String reserveId, String cancelDate, String cancelTime) {
        Reserve reserve = reserves.get(Integer.parseInt(reserveId));
        if (reserve == null) return "" + Response.NOT_FOUND;
        if (!reserve.isActive() || reserve.isDone()) return "" + Response.NOT_ALLOWED;

        reserve.setActive(false);
        int payment = reserve.calculateCost(cancelDate, cancelTime);
        if (payment > 0) {
            credit -= payment;
            transactions.add(new Transaction(payment, cancelDate, cancelTime,
                    TransactionType.Cancellation_Penalty));
            return "" + payment;
        } else {
            return "" + Response.SUCCESS;
        }
    }

    public Response buyTimeshare(String timeshareDate, Timeshare timeshare) {
        int cost = timeshare.getValue();
        if (credit >= cost && timeshare.isUsable()) {
            timeshare.setTimeshareDate(LocalDate.parse(timeshareDate));
            timeshare.setCurrentGuest(this);
            timeshare.setUsable(false);

            this.credit -= cost;
            transactions.add(new Transaction(cost, timeshareDate, "12:00", TransactionType.Timeshare_Bill));
            return Response.SUCCESS;
        } else
            return Response.NOT_ALLOWED;
    }

    public void setCurrentResource(Resource currentResource) {
        this.currentResource = currentResource;
    }

    public Response useService(ServiceCategory serviceCategory, String hotelId, String timeStr, String startDate, String startTime) {
        int time = Integer.parseInt(timeStr);
        if (currentResource == null || !currentResource.getHotelId().equals(hotelId) ||
                !serviceCategory.timeValidation(startTime) || time > 4 || time < 1)
            return Response.NOT_ALLOWED;

        LocalDate dateService = LocalDate.parse(startDate);
        LocalDateTime dateTimeService = LocalDateTime.of(dateService, LocalTime.parse(startTime));
        if (isServiceByTheCategoryInThisDayExist(serviceCategory.getId(), dateTimeService))
            return Response.NOT_ALLOWED;

        Service newService = new Service(serviceCategory, dateTimeService, this, time);
        services.add(newService);
        transactions.add(new Transaction(newService.getCost(), dateTimeService, TransactionType.Service_Bill));
        return Response.SUCCESS;
    }

    private boolean isServiceByTheCategoryInThisDayExist(String serviceCategoryId, LocalDateTime dateTimeService) {
        for (Service service : services) {
            if (service.getCategory().getId().equals(serviceCategoryId)) {
                if (Duration.between(service.getStartDateTime(),
                        dateTimeService).toHoursPart() <= 24) {
                    return true;
                }
            }
        }
        return false;
    }

    public int calculateCostServices() {
        int value = 0;
        for (Service service : services)
            value += service.getCost();
        return value;
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public Response pay(int amount, String payDate, String payTime) {
        if (amount <= 0) return Response.NOT_ALLOWED;
        this.credit += amount;
        transactions.add(new Transaction(amount, payDate, payTime, TransactionType.Pay));
        return Response.SUCCESS;
    }

    public ArrayList<String> viewBalance() {
        ArrayList<String> details = new ArrayList<>();
        details.add("" + credit);
        for (Transaction transaction : transactions) {
            details.add(transaction.toString());
        }
        return details;
    }
}
