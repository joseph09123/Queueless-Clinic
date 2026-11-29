package clinic;

public class ClinicStaff {
    private int staffID;
    private String fullName;
    private String position;

    public ClinicStaff(int staffID, String fullName, String position) {

        // Validate staff ID
        if (staffID <= 0) {
            System.out.println("Invalid staff ID.");
            return;
        }

        // Validate staff name
        if (fullName == null || fullName.length() == 0) {
            System.out.println("Staff name cannot be empty.");
            return;
        }

        // Validate staff position
        if (position == null || position.length() == 0) {
            System.out.println("Staff position cannot be empty.");
            return;
        }

        // Assign values if all information is valid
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
