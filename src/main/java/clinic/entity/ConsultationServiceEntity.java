package clinic.entity;

import jakarta.persistence.*;

@Entity @Table(name="consultation_services",uniqueConstraints=@UniqueConstraint(columnNames="name"))
public class ConsultationServiceEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=100) private String name;
 @Column(length=500) private String description;
 @Column(nullable=false) private boolean active=true;
 protected ConsultationServiceEntity(){} public ConsultationServiceEntity(String name,String description){setName(name);this.description=description;}
 public Long getId(){return id;} public String getName(){return name;} public void setName(String v){if(v==null||v.isBlank())throw new IllegalArgumentException("Service name is required.");name=v.trim();} public String getDescription(){return description;} public void setDescription(String v){description=v;} public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
}
