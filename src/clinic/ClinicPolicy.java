
package clinic;

public class ClinicPolicy {

    private String barangayEligibility;
    private String patientVerification;
    private String slotCapacity;
    private String medicalUrgency;

    // Constructor
    public ClinicPolicy(String barangayEligibility,
                        String patientVerification,
                        String slotCapacity,
                        String medicalUrgency) {

        // Validate clinic policies
        if (barangayEligibility == null || barangayEligibility.length() == 0 ||
            patientVerification == null || patientVerification.length() == 0 ||
            slotCapacity == null || slotCapacity.length() == 0 ||
            medicalUrgency == null || medicalUrgency.length() == 0) {

            System.out.println("Clinic policy information cannot be empty.");
            return;
        }

        // Assign values if all information is valid
        this.barangayEligibility = barangayEligibility;
        this.patientVerification = patientVerification;
        this.slotCapacity = slotCapacity;
        this.medicalUrgency = medicalUrgency;
    }

    // Getters
    public String getBarangayEligibility() {
        return barangayEligibility;
    }

    public String getPatientVerification() {
        return patientVerification;
    }

    public String getSlotCapacity() {
        return slotCapacity;
    }

    public String getMedicalUrgency() {
        return medicalUrgency;
    }

    // Display clinic policies
    public void displayPolicy() {
        System.out.println("\n===== CLINIC POLICIES =====");
        System.out.println("1. " + barangayEligibility);
        System.out.println("2. " + patientVerification);
        System.out.println("3. " + slotCapacity);
        System.out.println("4. " + medicalUrgency);
    }
}

