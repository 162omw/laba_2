public class Passenger {
    private final String passportId;
    private final String fullName;

    public Passenger(String passportId, String fullName) {
        this.passportId = passportId;
        this.fullName = fullName;
    }

    public String getPassportId() {
        return passportId;
    }

    public String getFullName() {
        return fullName;
    }
}
