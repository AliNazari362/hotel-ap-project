public class UserService {

    private final Database database;

    public UserService(Database database) {
        this.database = database;
    }

    public Response validate(String id, String pass, UserType userType) {
        User user = database.getUser(id);
        if (user == null)
            return Response.NOT_FOUND;

        return user.validate(pass, userType);
    }

    public Response staffValidation(String hotelId, String id, String pass, UserType userType) {
        Response response = validate(id, pass, userType);
        if (response != Response.DUPLICATE_ID) return response;
        if (!database.isHotelExist(hotelId)) return Response.NOT_FOUND;

        Staff staff = (Staff) database.getUser(id);
        return staff.validateHotel(hotelId);
    }

    public Response staffValidation(String hotelId, String id, String pass) {
        Response response = validate(id, pass, UserType.RECEPTIONIST);
        if (response != Response.DUPLICATE_ID && response != Response.PERMISSION_DENIED)
            return response;

        if (!(database.getUser(id) instanceof Staff staff)) return Response.PERMISSION_DENIED;
        if (database.getHotel(hotelId) == null) return Response.NOT_FOUND;
        return staff.validateHotel(hotelId);
    }

    public Response isStaff(String id, String pass) {
        User user = database.getUser(id);
        if (user == null)
            return Response.NOT_FOUND;

        if (!user.verify(pass))
            return Response.INVALID_PASS;

        if (!(user instanceof Staff))
            return Response.PERMISSION_DENIED;

        return Response.DUPLICATE_ID;
    }
}
