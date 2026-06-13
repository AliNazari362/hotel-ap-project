import java.time.*;
import java.util.ArrayList;

public class Staff extends Person {

    private String birthYear;
    private String address;
    private final Hotel hotel;

    public Staff(
            String staffId, String pass,
            String firstName, String lastName,
            String nationalCode, String birthYear,
            String address, Hotel hotel) {
        super(staffId, pass, firstName, lastName, nationalCode, UserType.RECEPTIONIST);
        this.birthYear = birthYear;
        this.address = address;
        this.hotel = hotel;
    }

    public Staff(
            String staffId, String pass,
            String firstName, String lastName,
            String nationalCode, String birthYear,
            String address, Hotel hotel, UserType userType) {
        super(staffId, pass, firstName, lastName, nationalCode, userType);
        this.birthYear = birthYear;
        this.address = address;
        this.hotel = hotel;
    }

    public void setBirthYear(String birthYear) {
        this.birthYear = birthYear;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Hotel getHotel() {
        return hotel;
    }

    public Response validateHotel(String hotelId) {
        if (hotelId.equals(getHotel().getId())) return Response.DUPLICATE_ID;
        else return Response.PERMISSION_DENIED;
    }

    public Response checkin(String resourceId, String reserveIdStr, String checkinDate, String checkinTime) {
        Resource resource = hotel.getResource(resourceId);
        if (!(resource instanceof Reservable reservable)) return Response.NOT_FOUND;

        Reserve reserve = reservable.getReserve(Integer.parseInt(reserveIdStr));
        if (reserve == null) return Response.NOT_FOUND;

        if (!reserve.isActive() || reserve.isDone() ||
                !LocalDate.parse(checkinDate).isEqual(reserve.getStartDate()) ||
                LocalTime.parse(checkinTime).isBefore(reserve.getReserveTime()))
            return Response.NOT_ALLOWED;

        reserve.setDone(true);
        reserve.setActive(true);
        reserve.getUser().setCurrentResource(reservable);
        reservable.setReserved(true);
        return Response.SUCCESS;
    }

    public String checkout(String resourceId, String reserveIdStr, String checkoutDate, String checkoutTime) {
        Resource resource = hotel.getResource(resourceId);
        if (!(resource instanceof Reservable reservableResource)) return "" + Response.NOT_FOUND;

        Reserve reserve = reservableResource.getReserve(Integer.parseInt(reserveIdStr));
        if (reserve == null) return "" + Response.NOT_FOUND;
        if (!reserve.isDone()) return "" + Response.NOT_ALLOWED;
        reserve.setActive(false);

        Guest user = reserve.getUser();
        int cost = reservableResource.calculateCost(checkoutDate, checkoutTime, reserve);
        cost += user.calculateCostServices();

        user.setCredit(user.getCredit() - cost);
        hotel.setValue(hotel.getValue() + cost);
        reservableResource.setReserved(false);

        user.addTransaction(new Transaction(cost, checkoutDate, checkoutTime, TransactionType.Checkout_Bill));
        return "" + cost;
    }
}