
package ClinicQ;

public class ClinicPolicy {

    private String barangayEligibility;
    private String patientVerification;
    private String slotCapacity;
    private String medicalUrgency;

    public ClinicPolicy(String barangayEligibility,
                        String patientVerification,
                        String slotCapacity,
                        String medicalUrgency) {

        this.barangayEligibility = barangayEligibility;
        this.patientVerification = patientVerification;
        this.slotCapacity = slotCapacity;
        this.medicalUrgency = medicalUrgency;
    }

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

    public void displayPolicy() {
        System.out.println("\n===== CLINIC POLICIES =====");
        System.out.println("1. " + barangayEligibility);
        System.out.println("2. " + patientVerification);
        System.out.println("3. " + slotCapacity);
        System.out.println("4. " + medicalUrgency);
    }
}
