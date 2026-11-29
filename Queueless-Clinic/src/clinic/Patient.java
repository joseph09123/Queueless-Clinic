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
        this.fullName = fullName;
        this.address = address;
        this.barangay = barangay;
        this.contactNumber = contactNumber;
    }

    public void updateEligibility(boolean eligibilityVerified) {
        this.eligibilityVerified = eligibilityVerified;
    }
}