abstract public class Person extends User {

    private String firstName;
    private String lastName;
    private String nationalCode;

    public Person(
            String id, String pass,
            String firstName, String lastName,
            String nationalCode, UserType userType) {
        super(id, pass, userType);
        this.firstName = firstName;
        this.lastName = lastName;
        this.nationalCode = nationalCode;
    }

    public String getName() {
        return firstName + " " + lastName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setNationalCode(String nationalCode) {
        this.nationalCode = nationalCode;
    }
}