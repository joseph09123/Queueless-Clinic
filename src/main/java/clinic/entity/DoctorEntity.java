package clinic.entity;

import jakarta.persistence.*;

@Entity @Table(name="doctors") @PrimaryKeyJoinColumn(name="user_id")
public class DoctorEntity extends UserEntity {
    @Column(name="license_reference",length=80) private String licenseReference;
    @Column(name="specialty",length=100) private String specialty;
    protected DoctorEntity(){}
    public DoctorEntity(String username,String email,String passwordHash,String fullName,String contactNumber,String licenseReference,String specialty){super(username,email,passwordHash,fullName,contactNumber);this.licenseReference=licenseReference;this.specialty=specialty;}
    @Override public String getRoleName(){return "DOCTOR";}
    public String getLicenseReference(){return licenseReference;} public void setLicenseReference(String v){licenseReference=v;}
    public String getSpecialty(){return specialty;} public void setSpecialty(String v){specialty=v;}
}
