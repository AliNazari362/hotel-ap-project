import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;

public class HotelService {

    private final Database database;
    private final UserService userService;

    public HotelService(UserService userService, Database database) {
        this.database = database;
        this.userService = userService;
        database.addUser(new User("admin", "AdminPass", UserType.ADMIN));
    }

    public Response addCategory(String id, String pass, String categoryId, String name, String description) {
        Response response = userService.validate(id, pass, UserType.ADMIN);
        if (response != Response.DUPLICATE_ID) return response;
        if (database.getCategory(categoryId) != null) return Response.DUPLICATE_ID;
        database.addCategory(new Category(categoryId, name, description));
        return Response.SUCCESS;
    }

    public Response addHotel(
            String id, String pass, String hotelId,
            String name, String city, String rate, String maxCapacity, String address) {
        Response response = userService.validate(id, pass, UserType.ADMIN);
        if (response != Response.DUPLICATE_ID) return response;
        if (database.getHotel(hotelId) != null) return Response.DUPLICATE_ID;
        database.addHotel(new Hotel(hotelId, name, city,
                Integer.parseInt(rate), Integer.parseInt(maxCapacity), address));
        return Response.SUCCESS;
    }

    public Response addResource(
            String id, String pass, String resourceId, String showingName,
            String maxCapacity, String value, String categoryId, String type, String hotelId) {
        Response response = userService.staffValidation(hotelId, id, pass, UserType.MANAGER);
        if (response != Response.DUPLICATE_ID) return response;

        Category category = database.getCategory(categoryId);
        if (category == null) return Response.NOT_FOUND;

        Manager manager = (Manager) database.getUser(id);
        return manager.addResource(resourceId, showingName, Integer.parseInt(maxCapacity),
                Integer.parseInt(value), category, type);
    }

    public Response editResource(
            String id, String pass, String resourceId, String showingName,
            String maxCapacity, String value, String categoryId, String type, String hotelId) {
        Response response = userService.validate(id, pass, UserType.MANAGER);
        if (response != Response.DUPLICATE_ID) return response;

        Category category = database.getCategory(categoryId);
        if (!categoryId.equals("-") && category == null) return Response.NOT_FOUND;
        if (!type.equals("-") || !hotelId.equals("-")) return Response.PERMISSION_DENIED;

        Manager manager = (Manager) database.getUser(id);
        return manager.editResource(resourceId, showingName, maxCapacity, value, category);
    }

    public Response removeResource(String id, String pass, String resourceId, String hotelId) {
        Response response = userService.staffValidation(hotelId, id, pass, UserType.MANAGER);
        if (response != Response.DUPLICATE_ID) return response;

        Manager manager = (Manager) database.getUser(id);
        return manager.removeResource(resourceId);
    }

    public Response addStaff(
            String id, String pass, String staffId, String staffPass,
            String firstName, String lastName, String nationalCode,
            String birthYear, String address, String staffType, String hotelId) {
        Response response = userService.validate(id, pass, UserType.ADMIN);
        if (response != Response.DUPLICATE_ID) return response;

        Hotel hotel = database.getHotel(hotelId);
        if (hotel == null) return Response.NOT_FOUND;
        if (database.isUserExist(staffId)) return Response.DUPLICATE_ID;

        Staff staff;
        if (staffType.equals("manager")) {
            staff = new Manager(staffId, staffPass,
                    firstName, lastName, nationalCode, birthYear, address, hotel);
        } else {
            staff = new Staff(staffId, staffPass,
                    firstName, lastName, nationalCode, birthYear, address, hotel);
        }
        database.addUser(staff);
        return Response.SUCCESS;
    }

    public Response editStaff(
            String id, String pass, String staffId, String staffPass,
            String firstName, String lastName, String nationalCode,
            String birthYear, String address, String staffType, String hotelId) {
        Response response = userService.validate(id, pass, UserType.ADMIN);
        if (response != Response.DUPLICATE_ID) return response;
        User user = database.getUser(staffId);
        if (!(user instanceof Staff staff)) return Response.NOT_FOUND;
        if (!hotelId.equals("-") || !staffType.equals("-")) return Response.PERMISSION_DENIED;

        if (!staffPass.equals("-")) staff.setPass(staffPass);
        if (!firstName.equals("-")) staff.setFirstName(firstName);
        if (!lastName.equals("-")) staff.setLastName(lastName);
        if (!nationalCode.equals("-")) staff.setNationalCode(nationalCode);
        if (!birthYear.equals("-")) staff.setBirthYear(birthYear);
        if (!address.equals("-")) staff.setAddress(address);
        return Response.SUCCESS;
    }

    public Response removeStaff(String id, String pass, String staffId) {
        Response response = userService.validate(id, pass, UserType.ADMIN);
        if (response != Response.DUPLICATE_ID) return response;
        if (!(database.getUser(staffId) instanceof Staff)) return Response.NOT_FOUND;
        database.removeUser(staffId);
        return Response.SUCCESS;
    }

    public Response addService(
            String id, String pass, String serviceId, String name, String type, String cost,
            String startTime, String endTime, String hotelId) {
        Response response = userService.staffValidation(hotelId, id, pass, UserType.MANAGER);
        if (response != Response.DUPLICATE_ID) return response;

        Manager manager = (Manager) database.getUser(id);
        return manager.addServiceCategory(serviceId, name, type, cost, startTime, endTime);
    }

    public Response editService(
            String id, String pass, String serviceId, String hotelId,
            String name, String type, String cost, String startTime, String endTime) {
        Response response = userService.validate(id, pass, UserType.MANAGER);
        if (response != Response.DUPLICATE_ID) return response;
        if (!hotelId.equals("-")) return Response.PERMISSION_DENIED;

        Manager manager = (Manager) database.getUser(id);
        return manager.editServiceCategory(serviceId, name, type, cost, startTime, endTime);
    }

    public Response removeService(String id, String pass, String serviceId, String hotelId) {
        Response response = userService.staffValidation(hotelId, id, pass, UserType.MANAGER);
        if (response != Response.DUPLICATE_ID) return response;

        Manager manager = (Manager) database.getUser(id);
        return manager.removeServiceCategory(serviceId);
    }

    public Response addGuest(
            String id, String pass, String guestId, String guestPass,
            String firstName, String lastName,
            String nationalCode, String phoneNumber, String nationality) {
        Response response = userService.validate(id, pass, UserType.ADMIN);
        if (response != Response.DUPLICATE_ID) return response;
        if (database.isUserExist(guestId)) return Response.DUPLICATE_ID;

        database.addUser(new Guest(guestId, guestPass, firstName, lastName,
                nationalCode, phoneNumber, nationality, UserType.GUEST));
        return Response.SUCCESS;
    }

    public Response editGuest(
            String id, String pass, String guestId, String guestPass,
            String firstName, String lastName,
            String nationalCode, String phoneNumber, String nationality) {
        Response response = userService.validate(id, pass, UserType.ADMIN);
        if (response != Response.DUPLICATE_ID) return response;
        User user = database.getUser(guestId);
        if (!(user instanceof Guest guest)) return Response.NOT_FOUND;

        if (!guestPass.equals("-")) guest.setPass(guestPass);
        if (!firstName.equals("-")) guest.setFirstName(firstName);
        if (!lastName.equals("-")) guest.setLastName(lastName);
        if (!nationalCode.equals("-")) guest.setNationalCode(nationalCode);
        if (!phoneNumber.equals("-")) guest.setPhoneNumber(phoneNumber);
        if (!nationalCode.equals("-")) guest.setNationality(nationality);
        return Response.SUCCESS;
    }

    public Response removeGuest(String id, String pass, String guestId) {
        Response response = userService.validate(id, pass, UserType.ADMIN);
        if (response != Response.DUPLICATE_ID) return response;
        if (!(database.getUser(guestId) instanceof Guest)) return Response.NOT_FOUND;
        database.removeUser(guestId);
        return Response.SUCCESS;
    }

    public String reserve(
            String id, String pass, String hotelId, String resourceId,
            String startDate, String endDate, String createdDate, String reserveTime) {
        Response response = userService.validate(id, pass, UserType.GUEST);
        if (response != Response.DUPLICATE_ID) return "" + response;

        if (!database.isHotelExist(hotelId)) return "" + Response.NOT_FOUND;
        Resource resource = database.getHotel(hotelId).getResource(resourceId);
        if (resource == null) return "" + Response.NOT_FOUND;
        if (!(resource instanceof Reservable reservableResource)) return "" + Response.NOT_ALLOWED;

        Guest guest = (Guest) database.getUser(id);
        return guest.reserve(startDate, endDate, createdDate, reserveTime, reservableResource);
    }

    public String cancelReserve(
            String id, String pass, String reserveId, String cancelDate, String cancelTime) {
        Response response = userService.validate(id, pass, UserType.GUEST);
        if (response != Response.DUPLICATE_ID) return "" + response;

        Guest guest = (Guest) database.getUser(id);
        return guest.cancelReserve(reserveId, cancelDate, cancelTime);
    }

    public Response checkin(
            String id, String pass, String hotelId, String resourceId,
            String reserveId, String checkinDate, String checkinTime) {
        Response response = userService.staffValidation(hotelId, id, pass);
        if (response != Response.DUPLICATE_ID) return response;

        Staff staff = (Staff) database.getUser(id);
        return staff.checkin(resourceId, reserveId, checkinDate, checkinTime);
    }

    public String checkout(
            String id, String pass, String hotelId, String resourceId,
            String reserveId, String checkoutDate, String checkoutTime) {
        Response response = userService.staffValidation(hotelId, id, pass);
        if (response != Response.DUPLICATE_ID) return "" + response;

        Staff staff = (Staff) database.getUser(id);
        return staff.checkout(resourceId, reserveId, checkoutDate, checkoutTime);
    }

    public Response useService(
            String id, String pass, String hotelId, String serviceCategoryId,
            String time, String startDate, String startTime) {
        Response response = userService.validate(id, pass, UserType.GUEST);
        if (response != Response.DUPLICATE_ID) return response;

        if (!database.isHotelExist(hotelId)) return Response.NOT_FOUND;
        ServiceCategory serviceCategory = database.getHotel(hotelId).getServiceCategory(serviceCategoryId);
        if (serviceCategory == null) return Response.NOT_FOUND;

        Guest guest = (Guest) database.getUser(id);
        return guest.useService(serviceCategory, hotelId, time, startDate, startTime);
    }

    public Response pay(String id, String pass, String amount, String payDate, String payTime) {
        Response response = userService.validate(id, pass, UserType.GUEST);
        if (response != Response.DUPLICATE_ID) return response;

        Guest guest = (Guest) database.getUser(id);
        return guest.pay(Integer.parseInt(amount), payDate, payTime);
    }

    public ArrayList<String> viewBalance(String id, String pass) {
        Response response = userService.validate(id, pass, UserType.GUEST);
        if (response != Response.DUPLICATE_ID) {
            ArrayList<String> logs = new ArrayList<>();
            logs.add(response.toString());
            return logs;
        }

        Guest guest = (Guest) database.getUser(id);
        return guest.viewBalance();
    }

    public Response buyTimeshare(
            String id, String pass, String hotelId, String resourceId, String timeshareDate) {
        Response response = userService.validate(id, pass, UserType.GUEST);
        if (response != Response.DUPLICATE_ID) return response;

        if (!database.isHotelExist(hotelId)) return Response.NOT_FOUND;
        Resource resource = database.getHotel(hotelId).getResource(resourceId);
        if (resource == null) return Response.NOT_FOUND;
        if (!(resource instanceof Timeshare timeshare)) return Response.NOT_ALLOWED;

        Guest guest = (Guest) database.getUser(id);
        return guest.buyTimeshare(timeshareDate, timeshare);
    }

    public Response addComment(String id, String pass, String hotelId, String resourceId, String comment) {
        Response response = userService.validate(id, pass, UserType.GUEST);
        if (response != Response.DUPLICATE_ID) return response;
        Hotel hotel = database.getHotel(hotelId);
        if (hotel == null) return Response.NOT_FOUND;

        Resource resource = hotel.getResource(resourceId);
        if (resource == null) return Response.NOT_FOUND;
        resource.addComment(comment, (Guest) database.getUser(id));
        return Response.SUCCESS;
    }

    public ArrayList<String> search(String word) {
        ArrayList<String> reports = new ArrayList<>();
        word = word.toLowerCase();
        for (Hotel hotel : database.getHotels().values()) {
            for (Resource resource : hotel.getResources().values()) {
                if (hotel.getName().toLowerCase().contains(word) ||
                        resource.getCategory().getName().toLowerCase().contains(word) ||
                        resource.getShowingName().toLowerCase().contains(word))
                    reports.add(hotel.getId() + "-" + resource.getId());
            }
        }
        if (reports.isEmpty()) reports.add("not-found");
        else Collections.sort(reports);

        return reports;
    }

    public ArrayList<String> searchGuest(String id, String pass, String word) {
        ArrayList<String> reports = new ArrayList<>();
        Response response = userService.isStaff(id, pass);
        if (response != Response.DUPLICATE_ID) {
            reports.add(response.toString());
            return reports;
        }

        word = word.toLowerCase();
        for (User user : database.getUsers().values()) {
            if (user instanceof Guest guest) {
                if (guest.getName().toLowerCase().contains(word)) {
                    reports.add(guest.getId());
                }
            }
        }

        if (reports.isEmpty()) reports.add("not-found");
        else Collections.sort(reports);
        return reports;
    }

    public String hotelReport(String id, String pass, String hotelId) {
        Response response = userService.staffValidation(hotelId, id, pass, UserType.MANAGER);
        if (response != Response.DUPLICATE_ID) return "" + response;

        Manager manager = (Manager) database.getUser(id);
        return manager.hotelReport();
    }

    public String categoryReport(String id, String pass, String categoryId, String hotelId) {
        Response response = userService.staffValidation(hotelId, id, pass, UserType.MANAGER);
        if (response != Response.DUPLICATE_ID) return "" + response;

        if (!database.isCategoryExist(categoryId)) return "" + response;
        Manager manager = (Manager) database.getUser(id);
        return manager.categoryReport(categoryId);
    }

    public ArrayList<String> reportOverdueCheckout(
            String id, String pass, String hotelId, String checkoutDate, String checkoutTime) {
        Response response = userService.staffValidation(hotelId, id, pass, UserType.MANAGER);
        ArrayList<String> reports = new ArrayList<>();
        if (response != Response.DUPLICATE_ID) {
            reports.add(response.toString());
            return reports;
        }

        Manager manager = (Manager) database.getUser(id);
        reports = manager.reportOverdueCheckout(LocalDateTime.of(
                LocalDate.parse(checkoutDate), LocalTime.parse(checkoutTime)));

        if (reports.isEmpty()) reports.add("none");
        return reports;
    }

    public ArrayList<String> reportRevenue(String id, String pass) {
        Response response = userService.validate(id, pass, UserType.ADMIN);
        ArrayList<String> reports = new ArrayList<>();
        if (response != Response.DUPLICATE_ID) {
            reports.add(response.toString());
            return reports;
        }

        int revenue = 0;
        for (Hotel hotel : database.getHotels().values()) {
            revenue += hotel.getValue();
            reports.add(hotel.getId() + " " + String.valueOf(hotel.getValue()));
        }

        if (!reports.isEmpty())
            reports.addFirst("TOTAL " + revenue);
        else reports.add("not-found");

        return reports;
    }
}
