import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;

public class Manager extends Staff {

    public Manager(
            String staffId, String pass, String firstName, String lastName,
            String nationalCode, String birthYear, String address, Hotel hotel) {
        super(staffId, pass, firstName, lastName, nationalCode, birthYear, address, hotel, UserType.MANAGER);
    }

    public Response addResource(
            String resourceId, String showingName,
            int maxCapacity, int value, Category category, String type) {
        Hotel hotel = getHotel();
        if (hotel.getResource(resourceId) != null) return Response.DUPLICATE_ID;

        ResourceType resourceType = ResourceType.valueOf(type.toUpperCase());
        hotel.addResource(resourceType.create(resourceId, value, hotel.getId(),
                category, resourceType, showingName, maxCapacity));
        return Response.SUCCESS;
    }

    public Response editResource(
            String id, String showingName, String maxCapacity, String value, Category newCategory) {
        Resource resource = getHotel().getResource(id);
        if (resource == null) return Response.NOT_FOUND;

        if (!showingName.equals("-")) resource.setShowingName(showingName);
        if (!maxCapacity.equals("-")) resource.setMaxCapacity(Integer.parseInt(maxCapacity));
        if (!value.equals("-")) resource.setValue(Integer.parseInt(value));
        if (newCategory != null) resource.setCategory(newCategory);

        return Response.SUCCESS;
    }

    public Response removeResource(String resourceId) {
        Resource resource = getHotel().getResource(resourceId);
        if (resource == null) return Response.NOT_FOUND;
        if (!resource.deleteAllowed()) return Response.NOT_ALLOWED;
        getHotel().removeResource(resourceId);
        return Response.SUCCESS;
    }

    public Response addServiceCategory(
            String serviceId, String name, String type, String cost,
            String startTime, String endTime) {
        Hotel hotel = getHotel();
        if (hotel.getServiceCategory(serviceId) != null) return Response.DUPLICATE_ID;
        hotel.addServiceCategory(new ServiceCategory(
                serviceId, name, type, Integer.parseInt(cost),
                LocalTime.parse(startTime), LocalTime.parse(endTime), hotel.getId()));
        return Response.SUCCESS;
    }

    public Response editServiceCategory(
            String serviceId, String name, String type, String cost,
            String startTime, String endTime) {
        ServiceCategory serviceCategory = getHotel().getServiceCategory(serviceId);
        if (serviceCategory == null) return Response.NOT_FOUND;

        if (!name.equals("-")) serviceCategory.setName(name);
        if (!type.equals("-")) serviceCategory.setType(type);
        if (!cost.equals("-")) serviceCategory.setCost(Integer.parseInt(cost));
        if (!startTime.equals("-")) serviceCategory.setStartTime(LocalTime.parse(startTime));
        if (!endTime.equals("-")) serviceCategory.setEndTime(LocalTime.parse(endTime));
        return Response.SUCCESS;
    }

    public Response removeServiceCategory(String serviceId) {
        Hotel hotel = getHotel();
        if (hotel.getServiceCategory(serviceId) == null) return Response.NOT_FOUND;
        hotel.removeServiceCategory(serviceId);
        return Response.SUCCESS;
    }

    public String hotelReport() {
        Hotel hotel = getHotel();
        HashMap<String, Resource> resources = hotel.getResources();

        int roomsCount = resources.values().stream().filter(resource ->
                resource.getType() == ResourceType.STANDARD).toList().size();
        int suitsCount = resources.values().stream().filter(resource ->
                resource.getType() == ResourceType.SUITE).toList().size();
        int timesharesCount = resources.values().stream().filter(resource ->
                resource.getType() == ResourceType.TIMESHARE).toList().size();
        int vipHallsCount = resources.values().stream().filter(resource ->
                resource.getType() == ResourceType.VIP_HALL).toList().size();

        return "Rooms: " + roomsCount + ", Suites: " + suitsCount +
                ", Timeshares: " + timesharesCount + ", VIP Halls: " + vipHallsCount;
    }

    public String categoryReport(String categoryId) {
        int allWithSpecificCategory = 0;
        int allWithSpecificCategoryAndActive = 0;
        for (Resource resource : getHotel().getResources().values()) {
            if (resource.getCategory().getId().equals(categoryId)) {
                allWithSpecificCategory++;
                if ((resource instanceof Reservable reservable)
                        && (reservable.isReserved()))
                    allWithSpecificCategoryAndActive++;
            }
        }
        return allWithSpecificCategory + " " + allWithSpecificCategoryAndActive;
    }

    public ArrayList<String> reportOverdueCheckout(LocalDateTime overDateTime) {
        ArrayList<String> reserveIds = new ArrayList<>();
        for (Resource resource : getHotel().getResources().values()) {
            if (resource instanceof Reservable reservableResource) {
                for (Reserve reserve : reservableResource.getReserves().values()) {
                    if (reserve.isDone() && reserve.isActive()) {
                        if (LocalDateTime.of(reserve.getEndDate(),
                                reserve.getReserveTime()).isBefore(overDateTime))
                            reserveIds.add(String.valueOf(reserve.getReserveId()));
                    }
                }
            }
        }
        return reserveIds;
    }
}