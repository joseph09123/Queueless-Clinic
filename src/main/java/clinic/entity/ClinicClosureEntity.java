package clinic.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name="clinic_closures",uniqueConstraints=@UniqueConstraint(columnNames="closure_date"))
public class ClinicClosureEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="closure_date",nullable=false) private LocalDate date;
 @Column(nullable=false,length=140) private String title;
 @Column(length=300) private String reason;
 @Column(name="full_day",nullable=false) private boolean fullDay=true;
 protected ClinicClosureEntity(){} public ClinicClosureEntity(LocalDate date,String title,String reason){this.date=java.util.Objects.requireNonNull(date);if(title==null||title.isBlank())throw new IllegalArgumentException("Closure title is required.");this.title=title.trim();this.reason=reason;this.fullDay=true;}
 public Long getId(){return id;} public LocalDate getDate(){return date;} public String getTitle(){return title;} public String getReason(){return reason;} public boolean isFullDay(){return fullDay;}
}
