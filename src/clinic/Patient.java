
package clinic;

public class Patient {
    private int patientID;
    private String fullName;
    private String address;
    private String barangay;
    private String contactNumber;
    private String classification;
    private boolean eligibilityVerified;

    public Patient(int patientID, String fullName, String address,
                   String barangay, String contactNumber,
                   String classification, boolean eligibilityVerified) {

        // Validate patient ID
        if (patientID <= 0) {
            System.out.println("Invalid patient ID.");
            return;
        }

        // Validate patient information
        if (fullName == null || fullName.length() == 0 ||
            address == null || address.length() == 0 ||
            barangay == null || barangay.length() == 0) {
            System.out.println("Patient information cannot be empty.");
            return;
        }

        // Validate contact number
        if (contactNumber == null || contactNumber.length() != 11) {
            System.out.println("Contact number must have 11 digits.");
            return;
        }

        // Validate patient classification
        if (classification == null || classification.length() == 0) {
            System.out.println("Classification is required.");
            return;
        }

        if (!(classification.equals("Regular") ||
              classification.equals("Senior") ||
              classification.equals("PWD") ||
              classification.equals("Pregnant") ||
              classification.equals("Child") ||
              classification.equals("Infant"))) {
            System.out.println("Invalid patient classification.");
            return;
        }

        // Assign values if all information is valid
        this.patientID = patientID;
        this.fullName = fullName;
        this.address = address;
        this.barangay = barangay;
        this.contactNumber = contactNumber;
        this.classification = classification;
        this.eligibilityVerified = eligibilityVerified;
    }

    public int getPatientID() {
        return patientID;
    }

    public String getFullName() {
        return fullName;
    }

    public String getAddress() {
        return address;
    }

    public String getBarangay() {
        return barangay;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getClassification() {
        return classification;
    }

    public boolean isEligibilityVerified() {
        return eligibilityVerified;
    }

    public void updateProfile(String fullName, String address,
                              String barangay, String contactNumber) {

        // Validate patient information
        if (fullName == null || fullName.length() == 0 ||
            address == null || address.length() == 0 ||
            barangay == null || barangay.length() == 0) {
            System.out.println("Patient information cannot be empty.");
            return;
        }

        // Validate contact number
        if (contactNumber == null || contactNumber.length() != 11) {
            System.out.println("Invalid contact number.");
            return;
        }

        // Update profile if all information is valid
        this.fullName = fullName;
        this.address = address;
        this.barangay = barangay;
        this.contactNumber = contactNumber;

        System.out.println("Patient profile updated successfully.");
    }

    public void updateEligibility(boolean eligibilityVerified) {
        this.eligibilityVerified = eligibilityVerified;
    }
}
