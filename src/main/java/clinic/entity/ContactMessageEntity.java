package clinic.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="contact_messages") public class ContactMessageEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(nullable=false,length=120) private String name; @Column(nullable=false,length=120) private String email; @Column(length=30) private String contactNumber; @Column(nullable=false,length=120) private String subject; @Column(nullable=false,length=3000) private String message; @Column(nullable=false) private LocalDateTime submittedAt=LocalDateTime.now(); @Column(nullable=false,length=20) private String status="NEW"; protected ContactMessageEntity(){} public ContactMessageEntity(String name,String email,String contact,String subject,String message){this.name=name;this.email=email;this.contactNumber=contact;this.subject=subject;this.message=message;} public Long getId(){return id;} public String getName(){return name;} public String getEmail(){return email;} public String getContactNumber(){return contactNumber;} public String getSubject(){return subject;} public String getMessage(){return message;} public LocalDateTime getSubmittedAt(){return submittedAt;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
