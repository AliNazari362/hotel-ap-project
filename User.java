public class User {

    private final String id;
    private String pass;
    private final UserType userType;

    public User(String id, String pass, UserType userType) {
        this.id = id;
        this.pass = pass;
        this.userType = userType;
    }

    public UserType getType() {
        return userType;
    }

    public String getId() {
        return id;
    }

    public boolean verify(String plainPass) {
        return this.pass.equals(plainPass);
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public Response validate(String pass, UserType type) {
        if (this.userType != type)
            return Response.PERMISSION_DENIED;

        if (!this.verify(pass))
            return Response.INVALID_PASS;

        return Response.DUPLICATE_ID;
    }
}