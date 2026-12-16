package clinic;

public class Doctor extends Person {
    private String specialty;
    private String licenseReference;

    public Doctor(int doctorId, String fullName, String specialty, String licenseReference) {
        if (!setPersonDetails(doctorId, fullName)) throw new IllegalArgumentException("Valid doctor identity is required.");
        if (specialty == null || specialty.isBlank()) throw new IllegalArgumentException("Doctor specialty is required.");
        this.specialty = specialty.trim();
        this.licenseReference = licenseReference == null ? "" : licenseReference.trim();
    }
    public String getSpecialty() { return specialty; }
    public String getLicenseReference() { return licenseReference; }
    @Override public String getPersonType() { return "Doctor"; }
    @Override public String getPortalName() { return "Doctor Portal"; }
}
