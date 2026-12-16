package clinic;

// ClinicStaff inherits common person information from Person
public class ClinicStaff extends Person {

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

        // Assign common person information from the parent class
        if (!setPersonDetails(staffID, fullName)) {
            return;
        }

        // Assign position if all information is valid
        this.position = position;
    }

    // Maintains compatibility with existing code using getStaffID()
    public int getStaffID() {
        return getPersonID();
    }

    public String getPosition() {
        return position;
    }

    // Polymorphism: provides the specific person type
    @Override
    public String getPersonType() {
        return "Clinic Staff";
    }

    @Override
    public String getPortalName() {
        return "Staff Portal";
    }
}
