package clinic.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Entity @Table(name="patients") @PrimaryKeyJoinColumn(name="user_id")
public class PatientEntity extends UserEntity {
    @NotBlank @Column(nullable=false, length=180) private String address;
    @NotBlank @Column(nullable=false, length=100) private String barangay;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=24) private PatientClassification classification;
    @Column(name="date_of_birth") private LocalDate dateOfBirth;
    @Column(name="eligibility_verified", nullable=false) private boolean eligibilityVerified;
    protected PatientEntity() {}
    public PatientEntity(String username,String email,String passwordHash,String fullName,String contactNumber,String address,String barangay,PatientClassification classification,LocalDate dateOfBirth) { super(username,email,passwordHash,fullName,contactNumber); setAddress(address); setBarangay(barangay); setClassification(classification); this.dateOfBirth=dateOfBirth; }
    @Override public String getRoleName(){return "PATIENT";}
    public String getAddress(){return address;} public void setAddress(String v){if(v==null||v.isBlank())throw new IllegalArgumentException("Address is required.");address=v.trim();}
    public String getBarangay(){return barangay;} public void setBarangay(String v){if(v==null||v.isBlank())throw new IllegalArgumentException("Barangay is required.");barangay=v.trim();}
    public PatientClassification getClassification(){return classification;} public void setClassification(PatientClassification v){classification=java.util.Objects.requireNonNull(v);}
    public LocalDate getDateOfBirth(){return dateOfBirth;} public void setDateOfBirth(LocalDate v){dateOfBirth=v;}
    public boolean isEligibilityVerified(){return eligibilityVerified;} public void setEligibilityVerified(boolean v){eligibilityVerified=v;}
}
