package clinic.entity;

import jakarta.persistence.*;

@Entity @Table(name="staff") @PrimaryKeyJoinColumn(name="user_id")
public class StaffEntity extends UserEntity {
    @Column(nullable=false,length=80) private String position;
    protected StaffEntity(){}
    public StaffEntity(String username,String email,String passwordHash,String fullName,String contactNumber,String position){super(username,email,passwordHash,fullName,contactNumber);setPosition(position);}
    @Override public String getRoleName(){return "STAFF";}
    public String getPosition(){return position;} public void setPosition(String v){if(v==null||v.isBlank())throw new IllegalArgumentException("Staff position is required.");position=v.trim();}
}
