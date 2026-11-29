package clinic;

public class ClinicStaff {
    private int staffID;
    private String fullName;
    private String position;

    public ClinicStaff(int staffID, String fullName, String position) {
        this.staffID = staffID;
        this.fullName = fullName;
        this.position = position;
    }

    public int getStaffID() {
        return staffID;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPosition() {
        return position;
    }
}